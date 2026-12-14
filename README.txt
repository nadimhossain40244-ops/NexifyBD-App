ডিজিটাল খাতা প্রো — ব্যবহার নির্দেশিকা
==========================================

এটি একটি সম্পূর্ণ অফলাইন দোকান-হিসাব অ্যাপ (বাকি/জমা/খরচ, কাস্টমার লেজার,
ক্যালকুলেটর ও বিল, রিপোর্ট, ব্যাকআপ)। ইন্টারনেট ছাড়াই চলে; সব তথ্য শুধু
আপনার নিজের ফোন/কম্পিউটারের ব্রাউজারে জমা থাকে — আমাদের কাছে বা অন্য
কোথাও কিছুই পাঠানো হয় না।

চালু করবেন কীভাবে
------------------
1. Zip ফাইলটি Extract/Unzip করুন।
2. ভেতরের "index.html" ফাইলটিতে ডাবল-ক্লিক করুন (বা ব্রাউজারে খুলুন)।
3. প্রথমবার খোলার সময় একটি "স্বাগতম" স্ক্রিন আসবে — সেখানে:
   - আপনার দোকানের নাম দিন
   - ভাষা বাংলা/English বেছে নিন
   - চাইলে নিজের একটি ৪ সংখ্যার PIN অথবা পাসওয়ার্ড সেট করুন (ঐচ্ছিক)

আপনার নিজের পাসওয়ার্ড / PIN
-----------------------------
- এই পাসওয়ার্ড/PIN সম্পূর্ণভাবে আপনি নিজে ঠিক করবেন — এটি কোনো সার্ভারে
  পাঠানো হয় না, শুধু আপনার ব্রাউজারে (localStorage) সংরক্ষিত থাকে।
- সেটিংস থেকে পরে যেকোনো সময় পাসওয়ার্ড/PIN বদলানো যায় (সেটিংস → PIN/পাসওয়ার্ড বদলান)।
- "অটো-লক" চালু রাখলে নির্দিষ্ট সময় অ্যাপ ব্যবহার না হলে এটি নিজে থেকেই লক হয়ে যাবে।
- পাসওয়ার্ড ভুলে গেলে সেটিংস থেকে রিকভার করার কোনো উপায় নেই (যেহেতু এটি সম্পূর্ণ
  অফলাইন, কোনো সার্ভার নেই) — শুধু "সব ডেটা মুছুন" দিয়ে নতুন করে শুরু করা যাবে।
  তাই পাসওয়ার্ড মনে রাখুন বা নিরাপদ জায়গায় লিখে রাখুন।

মোবাইলে অ্যাপের মতো ইনস্টল করা
--------------------------------
- Android (Chrome): index.html ব্রাউজারে খুলুন → মেনু (⋮) → "Add to Home screen" /
  "Install app" চাপুন। এরপর এটি সাধারণ অ্যাপের মতোই আইকন সহ হোম স্ক্রিনে বসে যাবে
  এবং ইন্টারনেট ছাড়াও চলবে।
- iPhone (Safari): index.html খুলুন → Share বাটন → "Add to Home Screen"।

ব্যাকআপ রাখা জরুরি
--------------------
- সেটিংস → "ব্যাকআপ নিন" — এতে একটি .json ফাইল ডাউনলোড হবে যাতে সব কাস্টমার ও
  লেনদেন থাকবে। ফোন বদলালে বা রিসেট করার আগে অবশ্যই ব্যাকআপ নিয়ে রাখুন।
- সেটিংস → "রিস্টোর" দিয়ে পরে সেই ব্যাকআপ ফাইল আবার লোড করা যাবে।
- রিপোর্ট পাতা থেকে CSV ফাইলও এক্সপোর্ট করা যায় (Excel-এ দেখার জন্য)।

ফোল্ডারে কী আছে
-----------------
- index.html   → মূল অ্যাপ (এটিই খুলবেন)
- manifest.json, sw.js, icon-*.png → অ্যাপটিকে ইনস্টলযোগ্য/অফলাইন করার জন্য
- README.txt   → এই নির্দেশিকা

সব ফাইল একই ফোল্ডারে রাখুন, নয়তো অ্যাপ আইকন/অফলাইন-মোড কাজ নাও করতে পারে
(শুধু index.html আলাদাভাবে খুললেও ব্যবহার করা যাবে, তবে ইনস্টল অপশন পাবেন না)।


Digital Khata Pro — User Guide
===============================

A fully offline shop-ledger app (dues / payments / expenses, customer ledger,
calculator & billing, reports, backup). Works without internet; all data stays
only in your own phone's/computer's browser — nothing is ever sent to us or
anywhere else.

Getting started
---------------
1. Extract/unzip this file.
2. Double-click "index.html" inside the folder (or open it in any browser).
3. On first launch you'll see a Welcome screen where you can:
   - enter your shop name
   - choose Bangla/English
   - optionally set your own 4-digit PIN or password

Your own password / PIN
------------------------
- You choose this yourself — it is never sent anywhere; it is stored only in
  your own browser (localStorage) on your own device.
- You can change it anytime from Settings → "Change PIN/password".
- Turn on "Auto-lock" to have the app lock itself automatically after a period
  of inactivity.
- If you forget it, there is no way to recover it from Settings (this app has
  no server) — the only option is "Erase all data" to start over. Please keep
  your password somewhere safe.

Installing like an app on your phone
--------------------------------------
- Android (Chrome): open index.html → menu (⋮) → "Add to Home screen" /
  "Install app". It will then sit on your home screen with its own icon and
  keep working without internet.
- iPhone (Safari): open index.html → Share button → "Add to Home Screen".

Backups matter
---------------
- Settings → "Backup data" downloads a .json file with all customers and
  transactions. Always take a backup before changing or resetting your phone.
- Settings → "Restore" lets you load that backup file back in later.
- The Reports page also lets you export a CSV file (to open in Excel).

What's in this folder
-----------------------
- index.html    → the app itself (open this)
- manifest.json, sw.js, icon-*.png → make the app installable/offline
- README.txt    → this guide

Keep all files in the same folder, or the app icon/offline mode may not work
(opening index.html alone still works as a webpage, just without the install
option).
