# Baaki

Baaki (Urdu: "the balance left") is an Android app for shopkeepers in
Pakistan who give goods on credit (udhaar). It tracks who owes what, shows the
total money owed, marks overdue customers, records payments, and opens WhatsApp
with a ready-written reminder. All data stays on the phone. The app works fully
offline and asks for no permissions.

## What it does

1. Add a customer: name, phone number, optional note.
2. Add a due: customer, amount in PKR, date given, optional due date.
3. Record a payment against a customer. The running balance drops.
4. Home screen: total owed right now, number of overdue customers, and this
   month's total recovered.
5. Customer list sorted by the amount owed; overdue people are marked.
6. Customer screen: "Send reminder" opens WhatsApp with a message that has the
   shop name and the amount. You tap send.
7. Settings: shop name (used in the reminder) and language
   (English / Urdu / Roman Urdu).

## How balances and overdue work

- A customer's balance = sum of that customer's dues minus sum of payments.
- A customer is overdue when they still owe money and at least one of their dues
  has a due date in the past.
- "Recovered this month" is the sum of payments dated in the current month.

## Get the app

Download the newest APK from the
[Releases](https://github.com/MuhammadAownRafaqat/baaki/releases) page and open
it on an Android phone with Android 7.0 or newer. WhatsApp must be installed to
open the reminder. Without WhatsApp, the app shares the message with any app
that can send text.

## Privacy

- The app has no internet permission. Nothing leaves the phone.
- No account, no login, no server.
- Android backup is on, so the phone's own backup can copy the database.
