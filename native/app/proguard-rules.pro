# No application-specific keep exceptions are currently needed.
# AAPT supplies the manifest roots (MainActivity and FanService). Lifecycle's
# consumer rules retain FanModel(Application) for the ViewModel factory.
# AdMob supplies its own adapter rules; reward and media callbacks are direct.
# Preferences and legacy SQLite/JSON use explicit string IDs, not class names.
# Audio, fonts and notification icons are referenced by R IDs. Keep any future
# reflection or JNI rules limited to the actual dynamically accessed members.
