"""Offline asset preparation. Requires numpy, scipy, FFmpeg/libvorbis and the
three numbered CC0 source MP3s (see AUDIO_ASSET_LICENSES.md) in argv[1]."""
import re
import subprocess
import sys
from pathlib import Path

import numpy as np
from scipy.ndimage import gaussian_filter1d

RATE, N, HANDLE = 24000, 655360, 12288
RAW = Path(__file__).resolve().parents[1] / "app/src/main/res/raw"
F = np.fft.rfftfreq(N, 1 / RATE)
T = np.arange(N) / N
TARGET = -20.5


def ff(*args, data=None):
    return subprocess.run(["ffmpeg", "-hide_banner", "-nostdin", *args],
                          input=data, capture_output=True, check=True)


def measure(samples):
    out = ff("-f", "f32le", "-ar", str(RATE), "-ac", "1", "-i", "-",
             "-af", "ebur128=peak=true", "-f", "null", "-",
             data=samples.astype("<f4").tobytes()).stderr.decode().split("Summary:")[-1]
    return tuple(float(re.search(key + r":\s+(-?[\d.]+)", out)[1]) for key in ("I", "Peak"))


def unit(a):
    return a / np.sqrt(np.mean(a*a))


def source(number, start):
    file = Path(sys.argv[1]) / f"{number}.mp3"
    pcm = ff("-loglevel", "error", "-i", str(file), "-ac", "1", "-ar", str(RATE),
             "-f", "f32le", "-").stdout
    a = np.frombuffer(pcm, "<f4").astype(float)[start*RATE:]
    # Overlap the end onto the start. The endpoints advance by one natural sample.
    ramp = np.linspace(0, np.pi/2, 3*RATE)
    x = a[:N].copy()
    x[:len(ramp)] = x[:len(ramp)]*np.sin(ramp) + a[N:N+len(ramp)]*np.cos(ramp)
    spectrum = np.fft.rfft(x)
    # Suppress narrow whistles/mains tones relative to local broadband energy.
    local = np.sqrt(gaussian_filter1d(abs(spectrum)**2, 380))
    return spectrum * np.minimum(1, 2.2*local / np.maximum(abs(spectrum), 1e-10))


def band(spec, low, high):
    return unit(np.fft.irfft(spec / np.sqrt((1+(low/np.maximum(F,.01))**8)*(1+(F/high)**6))))


def wave(hz, depth=0):
    # Exact integer cycles, with very slow phase drift rather than beating notes.
    return np.sin(2*np.pi*round(hz*N/RATE)*T + depth*np.sin(2*np.pi*3*T))


def render(name, number, start, low, high, noise_mix, body_mix, tones):
    spec = source(number,start)
    noise = np.fft.rfft(np.random.default_rng(number).normal(size=N))
    soft = noise / np.sqrt(F + low)
    air = unit(band(spec,low,high) + noise_mix*band(soft,low,high))
    air *= 1 + .017*wave(.18) + .012*wave(.39)
    body = band(spec,84,480) + .58*band(noise,80,285)
    for freq,level in tones:
        body += level*wave(freq,.8)
    body = unit(body)*body_mix
    # The two channels are mono stems, not a left/right listening mix.
    mix = np.column_stack((body,air))
    mix *= 10**((TARGET-measure(body+air)[0])/20)
    guarded = np.pad(mix, ((HANDLE,HANDLE),(0,0)), mode="wrap")
    path = RAW / (name+".ogg")
    ff("-y", "-f", "f32le", "-ar", str(RATE), "-ac", "2", "-i", "-",
       "-c:a", "libvorbis", "-q:a", "5", str(path),data=guarded.astype("<f4").tobytes())
    decoded = np.frombuffer(ff("-i",str(path),"-f","f32le","-").stdout,"<f4").reshape(-1,2)
    loop = decoded[HANDLE:HANDLE+N]
    loud, peak = measure(loop.sum(axis=1))
    seam = abs(loop[0]-loop[-1])/np.std(np.diff(loop,axis=0),axis=0)
    print(name, loud, "LUFS", peak, "dBTP; boundary step / RMS step",seam.round(2))
    assert len(loop)==N and abs(loud-TARGET)<1 and peak < -3 and max(seam)<4


# The air-conditioner recording is intentionally filtered and given only a
# very small body stem: it has no periodic blade signature or mechanical loop.
render("infinity_air",515859,5,75,4200,2.25,.08,[(118,.025)])
render("titanium_storm",453474,3,140,2900,.76,1.08,[(98,.33),(196,.23),(294,.09)])
render("cosmic_vortex",242042,12,190,3300,1.1,.68,[(132,.42),(264,.25),(396,.14),(528,.05)])
