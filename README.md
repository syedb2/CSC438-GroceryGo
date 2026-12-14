GroceryGo - CSC 438

A simple Kotlin Android app with Jetpack Compose, Navigation, ViewModel,
StateFlow, coroutines and a local Room database. Three screens: Home,
Add Item, and Item Details. Editing reuses the form inside Item Details.

Build and run
1. Extract GroceryGo_Source.zip to a normal local folder.
2. In Android Studio, choose Open and select the GroceryGo folder that
   contains settings.gradle.kts. Do not open its gradle subfolder.
3. Let Gradle sync. This PC uses Android Studio 2026.2.2, bundled JDK,
   Android SDK 37, build tools 36.0.0 and Gradle 9.6.0. The app supports
   Android API 24 and newer. Dependencies download on the first build.
4. Select the existing Medium Phone API 37.0 emulator and click Run app.
5. All groceries begin empty on a fresh install. The app needs no account,
   server, network permission or API key. Data stays in the app's Room DB.

Optional command-line checks, from the extracted project root:
  gradlew.bat assembleDebug testDebugUnitTest lintDebug
  gradlew.bat connectedDebugAndroidTest
Set JAVA_HOME to your Android Studio bundled JDK when using a terminal.
The emulator must already be running for connected tests.
IMPORTANT: GroceryFlowTest resets the app's grocery list. Use test data only.

Using the app
- Tap Add item. Enter a name (1-80 characters), quantity (1-9999 whole
  units), and unit price (US dollars, 0-999999.99, up to two decimals).
- Tap Save item. Invalid input stays in the form with an explanation.
- Tap an item name to open details. Edit item reuses the same fields.
- Purchased status can be changed from Home or Item Details.
- Delete item asks for confirmation. Cancel preserves the item.
- Total cost includes every item, including purchased items. It does not
  calculate tax, discounts or fetch live store prices.
- Closing or restarting the app preserves saved data. Uninstalling the app
  or clearing its storage removes its groceries. Unsaved input is a draft.

Code walkthrough
- MainActivity.kt: entry point, theme and ViewModel factory.
- GroceryApplication.kt: creates the repository once using by lazy.
- data/GroceryItem.kt: Room entity and item total, using integer cents.
- data/GroceryDao.kt: query, insert, update, purchased and delete operations.
- data/GroceryDatabase.kt: singleton Room database named grocerygo.db.
- data/GroceryRepository.kt: interface and small offline implementation.
- ui/GroceryViewModel.kt: observable state and suspend write operations.
- ui/GroceryApp.kt: three NavHost destinations, passing item IDs.
- ui/HomeScreen.kt: total, purchased count and LazyColumn of rows.
- ui/ItemInput.kt: shared input validation, conversion and money formatting.
- ui/ItemForm.kt: rememberSaveable form fields and validation messages.
- ui/ItemScreens.kt: Add Item, Item Details, edit mode and delete dialog.
- ui/GroceryTheme.kt: green and white Material 3 colors.
- res/values/strings.xml: UI labels and messages.

Course connections
- Intro to Kotlin: data classes, null-safe parsing, functions and conditionals.
- Weeks 2-3: Empty Activity, composables, Column/Row, modifiers and wireframes.
- Weeks 4-5: buttons, input fields, state, state hoisting and numeric input.
- Week 7: local JUnit tests and Compose instrumentation tests.
- Week 8: LazyColumn, items and launcher artwork.
- Weeks 9-10: ViewModel, StateFlow, architecture, NavHost and back stack.
- Week 11: suspend functions and coroutines.
- Weeks 12-13: repository, Room entity/DAO/database, persistence and CRUD.
Network/API/cloud lessons are outside this app's requested scope.

GitHub preparation
The ZIP excludes build folders, .gradle, .idea, local.properties, signing
keys and emulator data. It includes the Gradle wrapper and .gitignore.
Create a GitHub repository and upload or push only after reviewing the
source. No repository has been published and no assignment has been sent.

References
Supplied CSC 438 lectures and final-project PDFs, Prof. Joseph Tooker.
https://developer.android.com/build/migrate-to-built-in-kotlin
https://developer.android.com/training/data-storage/room
https://developer.android.com/codelabs/jetpack-compose-navigation
https://developer.android.com/jetpack/androidx/releases/test

Team: Danial S and Syed B. Group-reported allocation: 50% each.
AI assistance was used to implement, test and prepare this project.
Review the source and rehearse explaining it before submission.
