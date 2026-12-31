# Dinner Dial

An offline Android app that picks dinner by how much effort you want to put in. The whole app is `assets/index.html`.

Every push builds it. Open the Actions tab, pick the latest run and download `dinner-dial`. Inside is the APK to install on the phone.

Each build is signed with a temporary debug key, so Android will not install a new build over an old one. Uninstall the old one first, which clears saved prices. A permanent signing key would fix that. Keep one out of this public repo.
