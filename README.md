# GroceryGo

GroceryGo is an offline Android app for planning a grocery trip, tracking what is in the cart and seeing the expected total. Built for CSC 438 Mobile Application Development at the College of Staten Island.

- Add groceries with a name, quantity and unit price in US dollars.
- View, edit, check off or delete an item. Deletion requires confirmation.
- Switch between **All**, **To buy** and **Purchased**. The trip total covers the full list in every view.
- Search by item name, compare the total to a saved trip budget, or share the checklist through Android’s share sheet.
- Close and reopen the app to find the saved list and purchased status.

GroceryGo follows the system light or dark theme.

<img src="docs/grocerygo-home.png" width="245" alt="GroceryGo trip list in light mode"> <img src="docs/grocerygo-dark.png" width="245" alt="GroceryGo trip list in dark mode">

## Run in Android Studio

1. Clone this repository or extract the source ZIP. Open the `GroceryGo` directory containing `settings.gradle.kts`.
2. Install Android SDK **37.0** and build tools **36.0.0** in SDK Manager. Use a Java 25 Gradle JDK or let Gradle resolve its configured Java 25 toolchain. The wrapper downloads Gradle 9.6.0.
3. Sync the project. Start an emulator or connect an Android device running API 24 or newer, then run the `app` configuration.
4. A fresh install opens with an empty list. The app requires no account, network permission or API key.

From the project directory on macOS or Linux:

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest
```

On Windows use `gradlew.bat`. Start a dedicated test emulator before running the connected tests. The UI suite clears GroceryGo's saved list and budget on the device it tests.

## How it works

| Layer | Role |
| --- | --- |
| Compose and Navigation | Material 3 layouts, a scrollable list, editable forms and three destinations. Editing reuses the Add Item form. |
| ViewModel | Exposes observable UI state and runs database writes in coroutines. |
| Repository and Room | Store groceries and a trip budget on the device. The v1 to v2 migration adds the budget table and preserves the original list. |
| Input validation | Validates whole quantities and prices with up to two decimals. Unit prices are kept as integer cents and the total sums quantity × unit price across all items. |

Prices are entered manually. The estimate excludes tax and discounts. Clearing app storage or uninstalling the app removes its local data.

## Verification

The December 14 build passed all five JVM unit tests. All five instrumented tests passed on Android API 28 and API 37 emulators. Android lint reported zero errors and 13 warnings. The emulator suite covers the shopping flow, scrolling, filters, search, the trip budget, Room persistence and the database upgrade from v1 to v2.

The app’s grocery bag artwork was generated with ImageGen and is bundled in `app/src/main/res/drawable-nodpi/grocery_bag.webp`. The prompt called for an isolated kraft paper bag with a lemon, leafy greens, a slender baguette and a coral apple, photographed at a three-quarter angle with warm studio light against a transparent background.

## Team

Danial Sheikh and Syed Wajid Bukhari report equal contributions. AI assistance was used for implementation, testing support and presentation preparation.
