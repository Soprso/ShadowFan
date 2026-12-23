# ShadowFan — additional motor and airflow recordings

The three source pages below each identify the recording as
[Creative Commons Zero 1.0 Universal](https://creativecommons.org/publicdomain/zero/1.0/).
CC0 permits commercial use, adaptation and offline redistribution without attribution.
Credit is included here for provenance. No network access is required to play the sounds.

| Bundled file | Source and creator | License | Profile-specific processing |
| --- | --- | --- | --- |
| `infinity_air.ogg` | [Air Conditioner Fan Hum](https://freesound.org/people/MATRIXXX_/sounds/515859/) by **MATRIXXX_** · [HQ source](https://cdn.freesound.org/previews/515/515859_6142149-hq.mp3) | CC0 1.0 | Used approximately 30.3 seconds starting at 5 s, including the overlap. Filtered low frequencies, blended broadband air and added a quiet 118 Hz component. |
| `titanium_storm.ogg` | [motor industrial turbine hum metal vibrate1.flac](https://freesound.org/people/kyles/sounds/453474/) by **kyles** · [HQ source](https://cdn.freesound.org/previews/453/453474_612689-hq.mp3) | CC0 1.0 | From 3 s. Tamed narrow metallic peaks; rolled off high frequencies, added low filtered air and gentle 98/196/294 Hz motor harmonics. |
| `cosmic_vortex.ogg` | [Computer Fan Loop](https://freesound.org/people/Ezcah/sounds/242042/) by **Ezcah** · [HQ source](https://cdn.freesound.org/previews/242/242042_1900515-hq.mp3) | CC0 1.0 | From 12 s. Smoothed computer-fan tones; blended soft air with a phase-drifting 132 Hz resonance and three quiet overtones. |

## Preparation

Source audio: Freesound's downloadable HQ MP3 previews, not the lossless masters.
The processing script `native/tools/render_audio.py` resamples to 24 kHz, joins the
signal with a three-second equal-power overlap, suppresses narrow spectral peaks,
and shapes the spectrum on a circular time base. Synthesized layers use deterministic
noise and periodic oscillators with integer cycle counts. No other samples were used.

Each Ogg Vorbis file stores **two mono stems** (body and air), not a stereo mix.
Their full-level sum is normalized to approximately −20.5 LUFS before playback gain.
The files include 12,288 repeated guard frames on each side of a 655,360-frame loop.
Only the interior is looped. To reproduce, save the three HQ inputs as
`515859.mp3`, `453474.mp3` and `242042.mp3` and supply their directory to the script.

This notice covers the three files listed above only. It does not assign a license
to the pre-existing Classic, Frost, Furnace or switch audio.
