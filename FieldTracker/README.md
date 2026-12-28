# Field Tracker (Android) — v2.0.0

Developed by Shobi. Works with the Odoo 18 module `hr_field_tracking`.

## Build the APK
1. Install Android Studio (any 2024 or newer version).
2. File > Open > choose this `FieldTracker` folder. Let Gradle sync (needs internet the first time).
   If Android Studio offers to upgrade the Android Gradle Plugin, accepting is fine.
3. Build > Build App Bundle(s) / APK(s) > Build APK(s).
4. The APK is at `app/build/outputs/apk/debug/app-debug.apk`. Copy it to the riders' phones
   (WhatsApp, USB or Google Drive) and install. Android will ask to allow "Install unknown apps".

For a signed release APK use Build > Generate Signed App Bundle or APK, and keep the keystore safe:
future updates must be signed with the same key.

## Rider setup (one time)
1. Manager: Odoo > Employees > open the rider > Field tracking tab > Create rider login.
   Note the username and temporary password, plus the server address and database shown on the tab.
2. Rider: open Field Tracker, enter the server address (e.g. http://203.0.113.10:8069), database name,
   username and temporary password, tap Log in, then choose their own password.
3. Tap "Allow running in background" and accept. On Xiaomi, Oppo, Vivo, Realme and Infinix phones
   also set Settings > Apps > Field Tracker > Battery to "No restrictions" and turn on Autostart.

Forgotten password: the manager taps Reset password on the employee and gives the rider a new temporary one.

## Managers
A user with the Field Tracking Manager role logs in to the same app and gets the manager screens
(dashboard, live map, attendance with late riders, riders, send messages and tasks). Log out from the top bar.

## Daily use
Company vehicle: if a vehicle is issued to you in Odoo, the app asks for the odometer (km) when you start and end a shift.
Inbox tab: messages and tasks from the office. Messages: tap OK, read. Tasks: tick the checklist, add a note,
Complete and submit. Works without internet; it is sent when the connection is back.
Attendance: tap Punch in when starting work and Punch out when leaving. Works without internet too.
Start shift -> location is sent every 30 s (set in Odoo) even with the screen off.
Without internet, locations are stored on the phone and sent when the connection is back.
End shift -> tracking stops.

Needs Android 8.0 or newer with Google Play services.

## Build the APK without Android Studio (GitHub, free)
1. Create a free account at github.com and a new private repository.
2. Upload all files of this folder (including the hidden `.github` folder) to the repository.
3. Open the Actions tab. "Build APK" runs automatically (about 5 minutes).
4. Open the finished run and download `FieldTracker-apk` under Artifacts. Unzip it to get `app-debug.apk`.

## Version 2.1.0
- Order booking works from the phone: the first time, all customers and items are downloaded once and saved on the phone; the "Sync" button refreshes them. The customer list, search and order screen open instantly, also without internet.
- Customer list: 50 at a time ("show 50 more"), results update as you type, "Today's route" first.
- Customer balances are not shown to order bookers.
- Needs field_tracking_order_booking 18.0.1.2.0 or newer in Odoo.

## Version 2.1.1
- My orders shows today only: today's sales amount and boxes sold (including orders not sent yet), then today's orders. Needs field_tracking_order_booking 18.0.1.2.1.

## Version 2.2.0
- My customers: "Today's customers" progress (done / not done) for the order booker's route, with Today / Not done / Done / All filters.
- Each of today's shops shows Done (order booked, or "No order" with a reason) or Not done. "No order" button with the reason list from Odoo; works offline (sent with the order queue).
- Managers see the same in Odoo: Field Tracking > Order booking > Route coverage.
- Works with field_tracking_order_booking 18.0.1.2.1.

## Version 2.2.1
- Order bookers with a weekly route see only that day's route customers (no "All" list). Odoo (field_tracking_order_booking 18.0.1.2.2) accepts orders and No order only for that day's route customers.

## Version 2.2.2
- GitHub build fix: the "Build APK" workflow no longer needs the `gradlew` file and finds the project even if it was uploaded inside a sub-folder. App screens are the same as 2.2.1.

## Version 2.2.3
- Order booking: quantity offers from the price list. Each item shows its offer ("Offer: Rs 1,615/pc on 20+ pcs (5 boxes) · 12 more pcs"); once the quantity reaches the minimum the price switches to the offer ("Offer applied") and the Review total uses it, so the phone total matches the Odoo order. Review shows "Saved with offers". Needs field_tracking_order_booking 18.0.1.2.7 or newer.

## Version 2.2.4
- Order booking: "📍 Save shop location" on each customer in My customers. Standing in the shop, the order booker saves its GPS position on the customer in Odoo (fresh high-accuracy GPS, refused if weaker than 30 m; replacing asks first). Saved customers show "📍 Location saved". Needs field_tracking_order_booking 18.0.1.2.8 or newer (Field Tracking › Order booking › Customer locations).

## Version 2.3.0
- Home › My sales (order bookers): invoiced sales this month incl. tax, last month same day, boxes, invoices, customers, returns, today, wholesale invoices and top products. Tap the sales tile for this month and last month by customer. Only the last 2 months.
- The figures change only when the order booker taps ⟳ Sync (no live/automatic refresh); "Last synced" shows when. The last synced figures stay on the phone and show offline.
- Order booking: wholesale rate for 5+ boxes (any mix of products). The cart shows "3.5 of 5 boxes – add 1.5 more", then "✔ Wholesale rate applied"; every line switches to the wholesale price and Review shows "Saved with wholesale rate", so the phone total matches Odoo. Prices are downloaded with the order booking Sync and work offline.
- Needs in Odoo: field_booking_sales_dashboard 18.0.1.0.0 (My sales) and field_booking_wholesale_rate 18.0.1.1.1 (wholesale, psm-test). Without them the app works as 2.2.4.
