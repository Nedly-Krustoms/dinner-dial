# Dinner Dial

An Android app that picks dinner by how much effort you want to put in. It works offline. The whole app is `assets/index.html`.

You can add your own recipes by typing them, pasting the text, or pasting a link. Opening a link is the only thing that uses the internet. It reads the recipe data that most recipe sites include in their pages.

A cuisine menu on the front screen narrows the dinners to one kind of food. The Shopping Planner tab turns a week of dinners into one shopping list. Settings has four looks to choose from. Sandwich Builder, a button on the front screen, lists sandwiches with its own effort dial, and suggests what to make with leftover meat from dinners you cooked.

There is a web version at https://nedly-krustoms.github.io/dinner-dial/. It works in any browser, and offline after the first visit. Prices, plans and recipes stay in the browser they were entered in.

Every push builds the phone app. Open the Actions tab, pick the latest run and download `dinner-dial`. Inside is the APK to install on the phone.

Each build is signed with a temporary debug key, so Android will not install a new build over an old one. Uninstall the old one first, which clears saved prices and your own recipes. In the app, copy a backup from Your recipes first and paste it back after. A permanent signing key would fix that. Keep one out of this public repo.
