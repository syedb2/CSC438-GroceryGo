# GroceryGo 2.6

GroceryGo is an offline Android app for planning a grocery trip, tracking what is in the cart and seeing the expected total. Built for CSC 438 Mobile Application Development at the College of Staten Island.

- Create an optional device-local profile with a username and password, sign in or sign out from Account, or continue as a guest before creating a profile. Credentials use a salted password hash; the profile and existing shopping data stay on this device.
- Open Purchase history to see checked-off items from the current trip and dated snapshots from earlier trips. Tap Add again to review the quantity and last unit price before adding a new unchecked item.
- Add groceries with a name, quantity and unit price in US dollars.
- Tap **Aisles** to group the list by Produce, Dairy, Bakery, Pantry, Frozen, and Other. To change the suggested aisle, choose another in the Add or Edit form.
- Star a grocery in Item Details. Tap **Favorites** on Home to start an editable draft with the last saved price. Removing a grocery leaves its favorite available.
- Tap **Import receipt** to review multiple items from a receipt photo. Edit or uncheck individual drafts before adding them.
- Scan a shelf tag to prefill a draft name and price. Take a photo or select one, then review the fields before saving.
- Use the plus and minus buttons in Item Details to adjust quantities and update the estimate immediately.
- View, edit, check off or delete an item. Deletion requires confirmation. The list offers **Undo** for the last removal during the current app session, restoring its quantity, price, and purchased status.
- Switch between **All**, **To buy** and **Purchased**. The trip total covers the full list in every view.
- Search by item name and sort by newest, name, or highest item total. Search and status filters work together with sorting.
- Compare the estimate to a saved budget and see the dollar value of the items still to buy. Share the checklist through Android’s share sheet.
- After checking off groceries, choose **Next trip** to reuse the list. Confirming saves checked-off items to purchase history, clears the checkmarks and keeps the items, prices, quantities, and budget.
- Close and reopen the app to find the saved list and purchased status.

GroceryGo follows the system light or dark theme.

<img src="docs/grocerygo-home.png" width="245" alt="GroceryGo trip list in light mode"> <img src="docs/grocerygo-receipt.png" width="245" alt="Three receipt drafts ready for review"> <img src="docs/grocerygo-dark.png" width="245" alt="GroceryGo trip list in dark mode">

## Run in Android Studio

1. Clone this repository or extract the source ZIP. Open the `GroceryGo` directory containing `settings.gradle.kts`.
2. Install Android SDK **37.0** and build tools **36.0.0** in SDK Manager. Use a Java 25 Gradle JDK or let Gradle resolve its configured Java 25 toolchain. The wrapper downloads Gradle 9.6.0.
3. Sync the project. Start an emulator or connect an Android device running API 24 or newer, then run the `app` configuration.
4. A fresh install opens the account screen. Create a local account or continue as a guest to start with an empty list. GroceryGo requires no API key or Android internet permission.

From the project directory on macOS or Linux:

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest
```

On Windows use `gradlew.bat`. Start a dedicated test emulator before running the connected tests. The UI suite clears GroceryGo's saved list and budget on the device it tests.

## Try the price-tag scanner

Tap **Scan price tag** beside **Add item** on Home, then take a clear photo of one label or pick the [sample price tag](docs/GroceryGo_Sample_Price_Tag.jpg) from your device. The expected draft is **ROLLED OATS** at **$4.79**. The scanner leaves the quantity editable and does not add anything automatically. Enter the price yourself if a label shows several prices, a multi-buy offer or a per-weight rate.

The app bundles the Latin-script model from [ML Kit Text Recognition](https://developers.google.com/ml-kit/vision/text-recognition/v2/android). Android’s [Photo Picker](https://developer.android.com/training/data-storage/shared/photo-picker) limits access to the image you choose. Camera captures use a temporary app cache file. Recognition works on the device without an internet connection.

## Try receipt import

Tap **Import receipt** → **Scan a receipt** → **Choose image**, then pick the [sample receipt](docs/GroceryGo_Sample_Receipt.jpg). The review should show eggs at $3.29, bananas at $0.87 and pasta at $1.49. Three selected lines total $5.65. Tap **Edit item** to change a line or uncheck it to skip it. Tap **Add selected items** when ready.

Use a clear, straight-on image with product names and two-decimal prices. The importer looks for recognizable product rows and skips common total, tax, discount and payment rows. It may miss unusual layouts, weight-based offers or abbreviations. Check the names and prices on the review screen before saving.

## How it works

| Layer | Role |
| --- | --- |
| Compose and Navigation | Material 3 layouts, a scrollable list, editable forms and receipt review. Editing reuses the Add Item form. |
| ViewModel | Exposes observable UI state and runs database writes in coroutines. |
| Repository and Room | Store groceries, aisles, favorite prices, a trip budget and purchase history. Database upgrades preserve the original list and suggest aisles for existing groceries. |
| Input validation | Validates whole quantities and prices with up to two decimals. Unit prices are kept as integer cents and the total sums quantity × unit price across all items. |
| Photo scanning | Converts a selected or captured image to text with ML Kit and uses conservative parsing to propose a unit price or a batch of receipt drafts. |

Prices come from manual entry or a photo you review. The estimate excludes tax and discounts. Clearing app storage or uninstalling the app removes its local data.

## Verification

The December 17 v2.6 build passed all 13 JVM tests and 14 instrumented tests on the Android API 37 emulator. Lint reported zero errors and 18 warnings. Manual emulator verification covered profile creation, rejecting an incorrect password, sign-in, sign-out, archiving a purchase in the next-trip flow, and re-adding an archived grocery.

The December 14 v2.5 build passed all 13 JVM tests. All 13 instrumented tests passed on Android API 28 and API 37 emulators. Android lint reported zero errors and 14 warnings. The instrumented suite covers the shopping flow, filters, the trip budget, Room persistence, the database migration, sorting, resetting the trip, quantity adjustment, deletion recovery, the Home scan shortcut aisles, favorites and on-device recognition of sample price-tag and receipt images.

The app’s grocery bag artwork was generated with ImageGen and is bundled in `app/src/main/res/drawable-nodpi/grocery_bag.webp`. The prompt called for an isolated kraft paper bag with a lemon, leafy greens, a slender baguette and a coral apple, photographed at a three-quarter angle with warm studio light against a transparent background.

## Team
h
Danial Sheikh and Syed Wajid Bukhari report equal contributions. AI assistance was used for implementation, testing support and presentation preparation.
