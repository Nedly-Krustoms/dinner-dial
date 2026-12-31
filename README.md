# Dinner Dial

An Android app that picks dinner by how much effort you want to put in. It works offline. The whole app is `assets/index.html`.

You can add your own recipes by typing them, pasting the text, or pasting a link. Opening a link is the only thing that uses the internet. It reads the recipe data that most recipe sites include in their pages.

The Shopping Planner tab turns a week of dinners into one shopping list. Settings has four looks to choose from.

Every push builds it. Open the Actions tab, pick the latest run and download `dinner-dial`. Inside is the APK to install on the phone.

Each build is signed with a temporary debug key, so Android will not install a new build over an old one. Uninstall the old one first, which clears saved prices and your own recipes. In the app, copy a backup from Your recipes first and paste it back after. A permanent signing key would fix that. Keep one out of this public repo.
