# ANTISKUF 0.3.0
Project sources extracted from ANTISKUF_UPDATE_02.zip so future edits are built directly.
- Real BLE Heart Rate Service, first valid pulse triggers two short phone vibrations per connection.
- Training start and pause signals; three long finish pulses, saved last duration.
- Separate event vibration setting and test controls.
- No simulated pulse, no device-specific watch vibration, no background recording.
- Photo selections remain on phone; no personal photos committed.
Test: install debug APK on Android; enable Bluetooth, pair compatible sensor, confirm first pulse signal, start/pause/resume/finish, disable event vibration and repeat, reopen app to see last duration.