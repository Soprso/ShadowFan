# FAN playback

Playback starts from the visible app in response to Power or **Start fan & timer**.
The non-exported `mediaPlayback` foreground service owns `FanLoop`, audio focus
and a platform MediaSession with a stop action. Playback continues
when the screen locks or the app is minimized, with or without a timer. Removing
the task, stopping playback from media controls, disconnecting headphones, or
permanent focus loss ends the session. Transient focus loss leaves the deadline
running and only resumes if it has not expired.

The deadline uses `SystemClock.elapsedRealtime()` and lives only in memory.
The service is non-sticky; reboot and process death cannot restore playback.
At steady speed it sleeps until the final ten-second fade. No exact alarms,
boot receiver, or periodic background worker are used.

`AudioProfiles.kt` maps stable skin IDs to resources and velocity curves.
Classic, Frost and Furnace retain their looping MediaPlayer and coupled
pitch/speed curves. The other profiles decode local Vorbis once on an IO worker,
then loop the body and airflow stems as two mono static AudioTracks. Each uses the
same loop length and playback parameters but airflow has its own intensity curve.
Only the selected profile plays, except for a 950 ms equal-power handoff after a
new profile is ready. Initial playback ramps in over 320 ms in addition to the
motor's velocity envelope. Both profiles receive the service's sleep and focus gain.

## Permissions and Play Console

- `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: user-initiated
  ongoing audio. For Android 14+ targets declare **Media playback** in Play
  Console's foreground service permissions section before release. Explain
  why interruption would stop the user's sleep sound and provide a demo video
  showing user initiation, background playback and the notification stop control.
- `WAKE_LOCK`: one partial lock shared by the playback engine during preparation
  and playback keeps the deadline fade reliable with the screen off. `FanLoop`
  releases it on interruption and termination. No display wake lock.
- Media-session notifications are exempt from the Android 13 notification
  runtime permission. System media control layout varies by Android version;
  the pause action also ends playback.
