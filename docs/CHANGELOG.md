# Changelog

What changed in each version of Splitr, newest first. The README has the current picture.

## 1.32
A calmer look, clearer editing and backup, and fixes, from a pass through every page, sheet and dialog.

- **Quieter Home:** the balance leads, in larger figures under a small grey label. The four shortcuts sit on the paper with no box around them. Groups, friends and Just me are slim rows in one panel, each with one line under the name: what the group needs next, or how many people. The Owed to you and You owe filter moved to the Groups tab, as chips beside Active.
- **Home with one group:** the group is the page. One card has its icon, dates and faces, who owes whom with Remind or Pay now, the latest expenses (up to three, fewer on a shorter phone) and Add expense. Once a trip ends with payments left, its main button is Remind, Pay now or Settle up. A new group offers three likely first expenses and an invite in place of "All settled up, ₹0"; a paid-off trip shows its cost, your share, who paid and the wrap-up. Settle up shows once there's something for you to settle, and See all from three groups. One friend and no groups works the same way.
- **Just me** gets its row on Home once it has an expense. Until then its shortcut is enough.
- **Footers start below the first screen** on Home, Groups, Insights and Profile, however little is on the page, so they are never cut by the bottom bar. Home's counts your own expenses ("12 expenses split since October") from the fifth one, and Profile's closes the page, with About Splitr above it.
- **Groups** no longer says "All settled up" before anything has been added.
- **One panel for a group's expenses:** the whole list is one white panel, with a thin line, the date, the trip day and the day's total over each day (pinned as you scroll). Times are left to the expense's own page. The faces moved up beside the group's name and the total spent sits beside the balance. The trip wrap-up hint is one line.
- **Payments in one step:** tapping a payment opens one sheet with both faces, the amount once, how it was paid and Record payment. "Change amount" is for a part payment, and paying by UPI uses the changed amount too. The separate Record payment sheet is gone.
- **Member sheet:** opens on the person: their face, name and balance, then Settle up and Ask for UPI, what they paid, their share and what they've paid back. Name, UPI ID and colour are behind one Edit row.
- **Payment recorded** is a paper receipt with a torn edge, stamped with the letterpress seal. It says how it was paid and how many payments are left in the group.
- **Trip wrap-up** has the seal with the trip's icon, the total, a bar for each day, the biggest spend, who paid the most, the biggest day and who paid what. The three count boxes and the top category are gone from the page.
- **Backup & restore is clearer:** Back up now opens its own sheet, the page shows the new backup straight away, passwords can be shown as you type, and restoring shows the backup's date instead of a long file name.
- **On its side, the phone shows everything:** all four tabs fit in the side bar, Add expense puts the amount beside the keypad, and sheets scroll so the field being typed in stays visible.
- **QR codes scan more easily:** the ones in the app (Scan to pay me, settling up, joining a group) have joined dots and squarer corners, like those on shared cards. The line under your own code now says friends enter the amount themselves.
- **Edit profile is a sheet:** your face and name stay at the top and change as you edit, with the fields under them and one Save changes button. Nothing changes on the page until you save, and closing with edits asks first. Add UPI ID opens the same sheet, ready to type.
- **Insights never opens on an empty month:** it opens on the latest week, month or 3 months with spending and says so ("Nothing in January yet, showing December"). Arrows beside the dates go back to the first expense. A past period is compared with the whole one before it.
- **Shared items match the app:** the trip wrap-up, payment reminder, invite card, report image and PDF use the seal, light amounts, faces and the app's QR code. The wrap-up picture follows the app's page and uses real names, never "You". The reminder is a paper receipt.
- **PDF report:** expenses take one line each, spacing tightens when that saves a page, and the foot says "Page 1 of 2". The preview on the share screen is the PDF itself.
- **Fix:** category percentages in reports are rounded so they add up to 100. A long UPI ID is shown in full.
- **Removed:** the web page report and the older trip summary image, which nothing opened any more.
- **Fix:** the confetti for a fully settled group never played, because the screen opened a moment before the payment was saved.
- **When only others still owe each other**, Home and the Groups tab say "3 payments left, none yours" in place of "Trip ended, settle up".
- **Settle up's count** ("3 of 13 payments made") follows the list below it, fewest payments or every debt.
- **Shortcuts** look the same on Home, Members and Just me (`QuickLink`), without rings or a box.
- **1:1 splits:** the receipt says "Split with Ira", the reminder hint no longer repeats the Remind button above it, and Insights no longer says "Ira, Ira".
- **Fix:** "About ₹301.67 each" is rounded, not cut to ₹301.66. A person has the same initials in lists and on their sheet.
- **Long names and small phones:** Home shortens a long name, never the amount after it; long group names fit on their own page; a receipt too tall for the screen fades out at the bottom.
- **TalkBack:** faces no longer read out initials, page titles are headings, fields say their label once, Mark paid and Ask for UPI say who for, colours say which is selected, and the trip's day chart is read out.
- **One main button per page:** solid teal is the page's main action and nothing else. Other actions (Settle up and Remind on a group, Remind on Home, See, Set budget, Add UPI ID, Ask for UPI) are pale green (`TonalButton`). Honey buttons are only on forest cards and screens, the intro's Get started included; coral is only the + in the bar. Record is now the main button of a payment's sheet.
- **Red only for money you owe, errors and deleting:** "3 payments to go", trip day tags, a missing UPI ID, spending more than last month and the night-backup permission are no longer red or green, but stone, grey or honey.
- **Lighter tabs:** the selected tab is raised in white (a lighter grey at night) on a slimmer track, in place of the solid black block, with no frame around it on the group page. How to split matches.
- **Round icon tiles** everywhere; Backup, Activity, Add expense and a few others had square ones.
- **Page headers** share one title size, start at the same height and are centred between the buttons. Group names and Home's "What are you splitting?" are black.
- **Sheets and dialogs at the app's size:** their windows went back to the phone's own scale, so everything in them was 11% larger than the page behind. They now match (`AppScaled`, `AppDialog`), and AM/PM fits on one line.
- **Amounts:** the ₹ sign and the paise are in the same weight as the rupees, no longer bolder. On large amounts they are a little lighter; in rows they are slightly larger than before.
- **One count of a trip's days:** a trip with dates has the same days and Day 1 on its page, in Insights, the wrap-up, the story and shared reports. In Insights, spending from before or after the trip has its own bar. The Trip dates sheet no longer counts a day too many.
- **Insights chart labels** are no longer cut off. With many bars it shows just the dates.
- **Status bar icons** are readable on Trip wrap-up and the payment screens, and behind sheets when Splitr is dark on a light phone.
- **Shared reports** (image, PDF, trip cards) use Poppins and the app's current colours in place of a serif font and an older green.
- **How to split:** closing the sheet with Back, X or a swipe leaves the split as it was. Only "Use this split" applies it.
- **Currency chips:** AED, SAR and QAR show Dh, SR and QR; the Arabic symbols were cut off.
- **Soft edges:** content fades out at the top and bottom of scrolling pages and sheets instead of being sliced off (`softVerticalScroll`, `softEdges`).

## 1.31
Two new features, from canvas boards 26 and 27, and the first public release.

- **Download:** the signed release APK is in this repo at `releases/Splitr.apk`. Invite friends now ends its message with that link, and the card says "Get it at github.com/iampradeepone/Splitr". The link is plain text; Splitr itself still never goes online.
- **Fonts:** Poppins is now the official Google Fonts build (SIL Open Font License, licence in `assets/licenses`).

- **Repeating expenses:** Add expense has a Repeat row under the description. Pick weekly, monthly (on that day, the last day, or a day you pick) or yearly, and when it stops (never, after a number of times, or at the end of a month). Splitr adds each copy on its day, with the same amount and split, when you open the app or in a once-a-day background check, and says so with Undo. Missed times are caught up, each with its own date. A group's repeats sit in a Repeating card at the top of its expenses; Manage skips the next one, pauses, resumes, edits (the times to come only) or stops it. Copies are ordinary expenses with a small "Repeats" tag. Works in groups, 1:1 and Just me. Removing someone who is in a repeat's split pauses it until it's edited. Only the phone that set up a repeat adds the copies, and each copy's ID comes from the repeat and its date, so syncing can't double it. Repeats are kept in backups and travel in the group file. Profile → Notifications turns off the note for copies added in the background. New table, with a database migration (version 8).
- **Split by items:** "How to split" has a Split by items tile. Type each dish and its price and tap the faces of who had it; shared dishes split equally. Then tax and service (an amount or a percent) and an optional tip (by share or equally), with a check that it all adds up to the bill, or "Set the amount to ₹X". It saves as an Exact split, so balances and settle up work as before; the items are kept with the expense, which then shows "Who had what" and the bill. Leaving the items page with changes asks first.
- **Richer sample data, with new names:** "Explore with sample data" now loads six spaces that show off most of the app, with fresh names throughout. Goa trip (with trip dates) has a flight paid by two people, a villa split by shares, water sports split exactly, a shack dinner split by items with tax, notes and places, and payments by UPI and cash. A Dubai trip, happening now, has bills in dirhams and US dollars at saved rates, beside rupee flights and visas, and a ₹3,00,000 budget. Flat 4B has repeating rent, Wi-Fi and house help (with their copies already made) and a paused Netflix, and the electricity is split by adjustment. Chai runs has a weekly repeat, a lunch split by percent and a birthday cake its subject isn't paying for. There is a 1:1 with Ira, and a settled Lonavala weekend under Hidden. Removing sample data, and its Undo, cover all six. Undo now brings back a hidden group as hidden and its repeats as this phone's own.
- **A new user's Home (canvas 31a):** before there's a group or an expense, Home asks "What are you splitting?" with six starter tiles: A trip, Flat or PG, Office chai and Dinners out open New group with that type picked; One friend opens a 1:1 and Just me the personal space. Under them, joining a friend's group by QR, then sample data.
- **Invite friends (canvas 32a):** a new card from the inviter: their initials and name on the app's Forest, "Splitting bills, not friendships.", three promises with brass icons and "Ask them for the app", in the app's Poppins. The message is now a short note in the sender's voice in place of the long emoji feature list. Unused invite strings removed.
- **Add expense on a small phone (canvas 34a):** a new expense still opens on the amount and its keypad, but the keypad no longer stays: "Next: what was it for?" (or tapping the description, a category or any row) puts it away, the amount folds into one line with Edit, and the keyboard opens on the description. The form then has the whole screen. The split is one line ("Split equally · ₹360 each" and who's in) that opens the split sheet, with "Paid by you" under it; repeat, place and note sit behind More details, which opens by itself when one is set. Category chips sit under the description. Editing an expense opens on the whole form; Edit brings the keypad back, and Back puts it away before it closes the page. The 1:1 page keeps its You paid / They paid choices. No change to how anything is split or saved.
- **Group page cards:** the "1 of 2" / "1 of 3" under the stacked cards (Trip wrap-up and the rest) is gone; it read like a step count. The cards peeking behind still show there's more.
- **Let Splitr run at night:** a row under Automatic backup shows whether the phone lets Splitr run in the background (battery use Unrestricted). If not, Allow opens a short sheet with the one switch to change and an Open settings button to Splitr's own settings page; back in Splitr it checks again and confirms. No new permission: the direct "allow" prompt would need REQUEST_IGNORE_BATTERY_OPTIMIZATIONS.
- **Fix:** reopening the nightly backup setup after picking a folder showed neither "where" option chosen; the choice now comes from the folder itself (the phone's own storage or not).
- **Fix:** `-PfreshId` is now read in a way Gradle's configuration cache tracks.
- **Fix, nightly backup ran in the morning:** the repeating 24-hour job was aimed at 2 am only for its first run; each later one was due a day after the last actually ran, so one late night moved every night after it to the morning, when the phone woke up. Now a 2 am alarm that may fire while the phone sleeps (no new permission) runs the backup, and a one-off catch-up job at about 2:20 am, set again each night, covers nights the alarm couldn't (only while charging, phones that stop apps in the background). Whichever runs first does the night. The alarm is set again after a restart, an app update or a time-zone change.
- **Footers without the play-in:** the page footers (Home, Groups, Insights, Profile) are drawn complete straight away, instead of drawing themselves in over about 1.5s each time a page loaded; the Groups total no longer counts up. Tapping the star still twinkles it.
- **Empty states in the middle of the screen:** for a new user, the Groups tab, Insights (the tab and a group's), a new group, a new 1:1, Just me and Search now center their empty state in the space between the header and the tab bar or Add expense button, instead of sitting just under the header. They scroll if they don't fit (large text, small phones). Shared helpers: `CenteredEmpty` and `CenteredEmptyItem` (for lists).
- **For testing:** `./gradlew -PfreshId assembleDebug` builds a second debug copy (app.splitr.fresh) with its own empty data, for checking what a new user sees.
- **Fix, memory leak (found by LeakCanary):** every time the app's screen was rebuilt (dark mode or theme change, font size, rotation, app lock), the old screen stayed in memory with its ViewModels, because of a bug in Compose 1.7's shared-element transitions. Moved to Compose 1.8.3 (BOM 2025.06.01, Material3 1.3.2), which fixes it; LeakCanary now reports nothing retained.
- **Backup & restore, reimagined (canvas 33):** nightly backup into a folder you pick with Android's folder picker (Drive, OneDrive, an SD card or a folder in Downloads; no storage permission, Splitr itself never goes online). A one-time setup sheet asks for the folder, a backup password (kept sealed by a key in the phone's secure hardware, Android Keystore) and how many copies to keep (3, 4, 5 or 7; 4 by default). It runs about 2 am, skips nights when nothing changed, can wait for charging, and deletes the oldest automatic copies past the limit; pinned copies, Back up now copies and "Before restoring" copies are never deleted. The page lists the copies (tap to restore, pin to keep), explains skipped and late nights, and shows a red card with the fix when a night fails, with a notification and a "Needs you" line on Profile. Restoring opens the backup first and shows its groups, expenses, repeats and payments against this phone, and what would be lost; with a backup folder, Splitr saves this phone as "Before restoring" first. "Just check it" proves a backup opens. Same .splitr format, so older backups still restore.
- **Fix:** opening the app no longer marks your own member rows as changed when your name and colour are the same, so syncing and nightly backups don't see a change that isn't there.
- **Trip day numbers:** a trip with dates counts Day 1 from its start date, so flights booked weeks before don't stretch the count.

## 1.30
A full design and usability pass.

- **A new look, on the paper:** Home and each group open with a big teal title over the amount, not a forest block. Amounts are set lighter, corners are squarer (4, 6 and 8 dp; 16 for sheet tops), lists are one card per item, and selected tabs and chips are near-black. The bottom bar is charcoal with a coral active tab and +. Opening a page zooms in from 85%; Back zooms out.
- **Profile:** flat like the other tabs. Your face and name sit centred with one line of numbers, then a "Scan to pay me" card with a large QR, your UPI ID, Copy and Share. Tap the QR for a bigger sheet.
- **About:** just the Splitr mark coming together, the name, "Splitting bills, not friendships." and the version. Rate, Tell a friend, Privacy, Send feedback and Licences are gone (Splitr is installed directly, not from a store).
- **Intro:** four slides, each in its own deep colour with a small animated drawing: a welcome, splitting a bill, settling with the fewest payments, and keeping everything on your phone. Get started is coral.
- **Fewer ways to the same place:** Home's first tile is Settle up (one group opens straight away, several open a picker). A group has two tabs, Expenses and Balances, with Insights as a link. Sharing and export are one "Share or export" sheet, and the ⋯ menu is down from 13 entries to 8.
- **Safer with your data:** Remove sample data asks first and can be undone. Leaving a changed expense asks before discarding it. An empty Split 1:1 is no longer saved. Menus, dialogs and the story viewer stay open through a rotation or theme switch. Links and shortcuts no longer stack extra copies of the app.
- **Permissions explained first:** Sync, Join and Scan open on a short explanation with an Allow button, instead of the system prompt. Profile → Sync between phones asks which group to sync.
- **Wording and names:** "Priya pays you", not "Priya pays You"; no ALL-CAPS labels; "Just me" and "Split 1:1" everywhere; your own avatar is the same on every screen; initials skip Jr and III; crore amounts read "₹12.4Cr"; payment failed and pending say "To Kavya".
- **Layout and touch:** labels line up with card edges, tap targets are 48 dp on the phone, Add expense fits at 200% text, and the first run, the empty pages and the sync screens are tidier.
- **Accessibility:** icon-only buttons have spoken names.
- **Privacy switches apply at once:** App lock and Block screenshots used to wait for Save changes, and were lost if you left Profile without saving. They now save when you switch them.
- **Settle up:** the forest box and the honey progress card are now one white card with "Coming to you" and "You pay" side by side (who from, who to) and the payments made along its foot.
- **Small fixes:** Appearance is an inline Phone / Light / Dark switch; the profile picture shows the colour you pick (it stayed teal); the UPI ID field is labelled like the name fields, with no "@"; a group's "Day 5" and day total sit on the right; the share icon is Android's share mark instead of an upload arrow; Home's Settle up quick link looks like the other three.
- **Just me:** an empty Just me shows a receipt drawing with Coffee, Groceries and Rent, which open Add expense already filled in. Add expense spans the bottom on its own (Set budget is on the card above), and the ⋯ menu keeps only Export CSV and Delete personal space. Adding from those starters no longer closes the app.
- **How fewest payments works:** a new explainer: "10 debts → 4 payments", then each person's balance as a bar either side of zero, then the payments that clear them. The old diagram is gone.
- **Hide balances removed:** the eye on Home and Groups is gone; amounts always show.
- **One look throughout:** groups and categories are drawn the same way everywhere, as a soft disc in their own colour (Groups tab, Search, Insights and the category picker, which now marks your pick with a tick); Just me keeps its forest tile. Every settings icon on Profile is the same light green disc (no more purple). Teal is the one colour for a page's main button, Settle up's "Remind everyone" included; each payment row has one light green button (Received or Mark paid with a tick), and reminding is a small link under the amount. The split sheet's switch matches every other switch. The Insights sheet says "you owe" and "you get back", like the group pages. Currency chips show the currency's symbol instead of flag emoji. New group's name is in the same white box as every other field.
- **"For you" is off Home for now:** the stories row (trip wrapped, month so far) no longer shows, so Home goes from the quick links straight to your groups. The stories code stays for later, and Trip wrap-up is still reachable from a trip's page.
- **Home group rows say what's next:** each group on Home shows the same tag as the Groups tab ("Trip ended, settle up" or "3 payments to go"), and none when nothing is waiting.
- **Home balance split bar:** under the overall balance, a thin bar in two parts shows how it's made: green for what you're owed, red for what you owe, each as long as its share, with both amounts under it. The headline takes the colour of the money: red when you owe overall, green when you're owed.
- **Sharing, hints, footer and privacy:** Share in a group's menu opens the report directly, with three formats: Image, PDF and Spreadsheet. The trip summary stays on the wrap-up stories and the group file in Sync & invite. When a group has more than one hint, they show as a stack with the next card peeking out and "1 of 3"; swipe or close the top one to bring up the next. The Groups footer shows one Groups icon in the seal. Turning App lock or Block screenshots on or off now asks for your fingerprint or PIN first.
- **Empty states and first run:** every empty page now follows the Just me recipe: a small picture of what will fill it, one line and up to three shortcuts. That covers no groups (Trip, Flat and Chai run open New group with that kind picked), Insights, Search, Activity history, Settle up, a new group and a new 1:1. Groups with only hidden ones says "Nothing active" with a link to them. A group with no expenses reads "Nothing spent yet" and stays under Active. Home on a fresh install drops the ₹0 and offers Create a group plus three shortcuts. Setting up your profile keeps your picture visible on the dark card. The lock screen gets the Profile footer's seal, with the button at the bottom. About's rising rings are now tiny hearts.
- **Polish, part two:** the group menu shows the group's own picture; the category sheet shows the brand tag until you pick one, then that category and a "Now:" line. Join a group's two ways in look equal, with a small "Fastest" tag on scanning. A new split icon (one line forking in two) replaces the shuffle-like arrows. On a group page, Insights moved to the top bar beside search, leaving Expenses and Balances as the only tabs. The Groups tab only shows the Active / Settled filter once a group is settled. "You" on Profile uses the same title as the other tabs. Inside a group, the word under each amount is grey, so only the amount carries colour. Sync between phones gets an icon of two phones with arrows between them, and "synced" uses a round two-arrow cycle.
- **Page footers, letterpress seal:** Home, Groups, Insights and Profile now end the same way, centred: a fine engraved rosette with the page's picture in the middle (the Splitr mark on Home, your groups, four small bars on Insights, the lock on Profile), the line pressed into the paper, a hairline either side of the honey star, and the small print. Insights gains its own sign-off, "See where it goes.", shown once there are expenses. The rosette turns into place once; Reduce Motion keeps it still.
- **Same type on every phone:** the phone's "Bold text" or "Font weight" setting no longer makes Splitr's text heavier (on a real phone Regular had turned SemiBold). Text size still follows the phone.
- **Exports:** the HTML report and the Trip summary image no longer use capitalised labels, and Trip summary's "Per day" is rounded to the rupee.

## 1.29.2
- **True edge to edge:** the hero itself now shows behind the clock on Home and Profile (the paper strip steps aside while it's there). On group pages and Just me the strip behind the clock is painted as the top of the hero, glow included, and follows the scroll, so the two read as one block. The night-mode outline that drew a line under the clock is gone.

## 1.29.1
- **Footers:** the Groups footer now plays in however you arrive at the tab (it could stay blank when opened from Home).

## 1.29
- **Edge-to-edge heroes:** Home, each group, Just me and Profile open with one forest block that runs under the status bar to both sides of the screen, with rounded bottom corners and a soft honey glow (no star). The status-bar icons turn light while it's under them.
- **Home:** a greeting, your balance and where it's from, and the person who matters most as a row inside the hero with Remind or Pay now. The quick links sit on a white panel on the hero's edge, with Add as a forest disc. Coming in and Going out, the separate Remind card and "Latest in your groups" are gone.
- **Groups and Just me:** back, search and ⋯ are glass buttons on the hero; Expenses, Balances and Insights (Search, History and Insights in Just me) float on its bottom edge.
- **Profile:** your pass is the hero, with Edit profile beside "You".
- **Footers:** Home, Groups and Profile end with a short sign-off of their own (faces, group icons, a lock). It plays in once when it first comes into view; tap the star to replay. Nothing moves with Reduce Motion.

## 1.28
- **Display size:** Splitr now draws at 90% of the phone's size by default; the Text size option in Profile is gone. The phone's own font and display size still apply.
- **Fixes from device screenshots:** a paper strip behind the clock so tabs don't scroll under it; one colour per person in Who paid; no star behind the faces on the group card; Balances lines wrap instead of cutting off the share.
- **Less repetition:** the biggest-day line in Insights shows only when another day is picked; an empty period is one card that names the period; Home shows Coming in and Going out only when both have money; the Just Me row drops "December ₹0".
- **Fits at large text:** "Add" on Home's quick links, one-line period labels in Insights ("Trip"), Your share under the total, one "Latest in your groups" heading, one-line page titles and the full UPI ID on the Profile card.

## 1.27
- **Home:** the fourth quick link is now **Just me**, in place of Scan to join (joining still lives in Groups and the app icon's shortcut).
- **Forest cards:** the dot grid in the top-right corner is gone from every forest surface; the honey star stays.
- **Stories:** the buttons at the foot of a story sit above the gesture bar.

## 1.26
- **Profile:** the Backup row says when you last backed up; a new **Sync between phones** row counts the groups you share; Appearance is one row with a small sheet.
- **Payment done:** "Goa trip is now settled for you" when a payment squares you up.
- **Share report:** an **Include your UPI QR, to get paid** option puts a scan-to-pay QR on the report image.
- **How it was paid:** payments remember UPI, Cash or Other. The record sheet asks, UPI flows fill it in, and Activity and the Settled story show it.
- **Trip dates:** set a trip's first and last day on New group or in Edit group. Headers use them, and the wrap-up appears the day after the trip ends.
- Database version 7 (trip dates on groups, method on payments), carried in sync and backups.

## 1.25
- **Split with a friend:** "You paid / Kavya paid", then split equally, they owe it all, or custom amounts. The button says the result ("Save, Kavya owes you ₹1,200").
- **Empty new group:** a picture, a line for the kind of group, and two starter tiles that open Add expense with the category chosen.
- **Category picker:** search ("petrol" finds Fuel), recent categories in the group, tabs per heading and a grid of tiles.
- **Date sheet:** Today, Yesterday and the two days before by name; the button names the choice.
- **Group menu:** a line under every row, and one **Edit group** row for name, type and trip dates.

## 1.24
- **Tab icons answer a tap:** the line icon fades to filled, then the house's roof nods, the people pop, the bars grow and the head bobs. Tap the selected tab to replay; the centre plus turns a quarter.

## 1.23
- **For you:** up to three story cards on Home (a wrapped trip, payments settled this month, your month's spending), each a few full-screen pages with progress bars, tap to move, hold to pause and swipe down to close.
- **Activity across all groups** for "See all activity".

## 1.22
- App shortcuts (Add expense, Scan, Settle up), hint cards in three tones, hide balances, rolling amounts, sticky day headers in Activity, loading shimmer, and two-pane Insights and Settle up on tablets.

## 1.21
- Intro, New group, Join, Profile, Members, Just me, Remind, Share report, Trip wrap-up, Backup, Sync and About rebuilt to the Forest & Paper design, plus Undo and Restore straight from Activity.

## 1.20
- Groups list, Balances, Activity, Search and Insights rebuilt, with two-pane groups on tablets.

## 1.19
- Add expense (with its own number pad), the split sheet, Group, Home, Settle up and the payment status screens rebuilt element by element to the design canvas.

## 1.18
- Payment outcomes from UPI apps (done, pending, failed), a success chime and matching haptics.

## 1.17
- **Forest & Paper:** a new look with warm paper, deep forest cards, honey highlights and coral for money you owe; Poppins type; 1.5-stroke icons with filled tab icons; a flat bottom bar and a side rail on tablets.

## 1.15 and 1.16
- An emulator UI audit and its follow-ups: an 8pt spacing rhythm, larger touch targets, scroll fades, large-text Home rows, decluttered group, home and settle screens, a payment moment and clearer empty states.

## 1.14

Fixes from a real road-trip export (Ujjain & Omkareshwar, 44 expenses over five days).

- **New categories:** *Temples & offerings* (darshan, aarti, prasad, pooja, hundi and more) and *Vehicle service & repairs* (alignment, tyres, puncture, mechanic, oil change). *Parking & tolls* is now *Parking, tolls & fines* and knows "penalty". Snacks know poha, jalebi, pakoda, vada pav and other road-side staples; Games knows VR. On that trip, 8 of the 9 entries left uncategorized now find a category. Place names are not keywords, so "Lunch - Omkareshwar" stays a meal.
- **Place:** an optional place on each expense ("Ujjain", "highway dhaba"), shown under the title, searchable, and carried in group files and exports. Database version 6.
- **Quick re-add:** titles a group keeps using (Tea, Diesel) appear as chips under the description on a new expense; one tap fills the title and its category.
- **No tolls yet:** a trip with two or more fill-ups and no tolls gets a gentle card with an *Add tolls* button.
- **Time to settle up:** a group with open balances and nothing new for two days gets a card that opens Settle up.
- **UPI IDs:** Settle up asks for the UPI ID of anyone who is owed and has none, so others can pay them in one tap.
- **Day by day:** Insights for a trip shows spending per day of the trip and the average per person per day.
- **Profile:** settings are grouped under *Your details*, *Security*, *Display* and *Your data*, and the "Private by design" card is gone from the profile (it stays on the welcome screen and in About).
- **About:** only the animated mark, name and version, the two lines about Splitr, and Share. The "Private by design" card, privacy policy and data-safety sheets are gone (`AboutLegal.kt` removed). The page fills the screen: close and replay at the top, the brand block centred, Share at the bottom; it scrolls only on short screens.
- **Premium polish** (from the canvas): amounts are set with the ₹ sign and paise smaller, in fixed-width digits (`MoneyText`, `FitMoneyText` in `ui/components/Polish.kt`).
  - *Home:* the greeting's second line says who's waiting, without amounts ("4 people owe you · you owe Ravi"), on up to two lines; the balance card shows owed against owe as one split bar with the two amounts at its ends; group rows show the other members' faces.
  - *Home:* no search or info buttons in the header, just your photo, the greeting and your name. The card shows your overall balance, then the one person who matters most right now ("Suraj owes you ₹870.83", with the group) and *Remind* (or *Settle* when you owe); when both directions have money a line says how much is coming in and going out. Under it, short pills: *New group*, *Split with a friend*, and *Settle up* only while something is owed. *Your groups* has *See all* (the All / Owed / Owe filter returns at four or more groups), *Latest* shows the last three expenses across groups, and friends and *Just me* share one *Just you and friends* list. *Just me* shows the month on its card with an *Only on this phone* tag and a *Set budget* offer, three tools (Search, History, Insights) and a single *Add expense* button. *Split with a friend* lists the people you already split with first; a new name and the contacts picker share one row.
  - *Group:* the dates (and, on trips, the number of days) under the name; one ⋯ button (share moved into it); four equal tools under the card (Sync, Search, History, Insights); one-line hints like *Trip wrap-up · See*; day headings stay pinned with the day's total and "Day 3" on trips; each expense keeps its title on one line with the amount beside it, and the time, who paid and what it means for you on the line under. *Balances* shows how much is left with a bar per payment, everyone's balance, then the fewest payments with names in full and *Open Settle up*. The ⋯ menu has three shortcuts (Sync & invite, Members, Share report) and short *Group*, *Export* and *Remove* lists; Hide says it's available once everyone is settled.
  - *Insights:* the space chips and period picker sit at the top, and a trip gets a *Whole trip* period, picked by default. One dark card holds the total, the comparison in words, and Your share, Expenses and Per day (or Avg each). The trend is slim bars with a dashed average; one bar is picked (the biggest at first) and shown underneath with its count and what it was mostly spent on, tap for its expenses. *Where it went* is a ring in each category's own colour, with a thin share bar on every row. *Who paid* is one bar split by person, then a row each. An empty period is one card with *See 3 months* (or *See whole trip*) and *Add expense*. Expense lists in the sheet drop the payer or group when the sheet already says it.
  - *Profile:* one dark pass card with your avatar and name on top and your UPI QR and full UPI ID (tap to copy) below; the pencil opens one card for look, name and UPI ID. Settings sit in quiet grouped cards (Security: App lock and Block screenshots; Display; Your data) with small labels, rounded-square icon tiles and one-line notes, and About is the last row.
  - *Groups:* one *Join* button opens a page with *Scan their code* and *Open a group file*; the summary card says who owes you ("Suraj owes you ₹870.83"); filter chips appear once you have four or more groups; each group card shows its type and dates, the spend and your balance, and a chip with how many payments are left. *New group* picks the type from six tiles, shows people as chips with you as *Me*, and the button names the group.
  - *Add expense:* "₹1,525 each, split 4 ways" under the amount; "Used often in this group" over the recent chips, with how often; the footer says what the expense means for you ("You'll owe Suraj ₹1,525").
  - *Split:* the five methods as one segmented row; the summary bar fills for every method once the bill adds up.
  - *Settle up:* the hero shows your balance and a segment per payment ("0 of 3 payments made"); your own payments come first as cards with *Remind* and *Mark received* (or *Pay*), everyone else's as compact rows with a note when the receiver has no UPI ID; the switch between fewest payments and every debt sits on that heading. *Remind* shows the message as a chat bubble first, with the tone under it. *Share report* shows its formats as one compact row of tiles.
  - *Members:* each person on one line with a small UPI tag, *Paid … · share …* under it, and what they get back or owe on the right; adding people sits at the bottom. *Sync & invite* is one card with the code, a short code to type and the nearby phones; *Activity* has filter chips (All, Expenses, Payments, Changes); *Search* keeps the space chips in view.
  - *Texture:* every green card (balance, group, settle up, insights, add expense, members, the profile banner) carries a faint halftone of dots, largest in the top-right corner and fading out before the amounts (`Modifier.halftone()` in `ui/components/Halftone.kt`). Static, cached per size, a touch stronger in dark mode.
- **Feel:** haptics with one vocabulary (`ui/components/Feel.kt`): a tick for chips and segments, a toggle for switches, a confirm for saving an expense and for a payment going through. Opening a group grows its card into the group's header (shared bounds across pages, off with reduced motion). The Home balance rolls from the old figure to the new one when it changes, instead of counting up from zero again.
- **Moments:** every recorded payment gets a full-screen *Payment recorded* moment, a tick drawing itself in a ring with the amount and who paid whom (`PaymentDone.kt`). A trip that has been quiet for two days offers a *Trip wrap-up*: total, days, per person per day, what took the most, who paid the most and the biggest day, shareable as an image (`TripWrap.kt`, `TripHints.wrap`, `Sharing.shareTripWrap`). Empty states show a small line illustration (`EmptyArt`).
- **Finish:** card and tile corners on the radius scale (cards and the bottom bar 24, tiles 18); the bottom bar floats over the pages, slightly see-through, and tabs scroll under it; dark mode's greys lean evergreen.
- **Font:** Plus Jakarta Sans replaces Figtree everywhere (`res/font/plus_jakarta_sans.ttf`, variable 200–800, subset to the same characters, about 97 KB). Same ₹ glyph and tabular figures.
- **Fixes from device screenshots:** bottom bar solid again (see-through showed text through it); a stronger fade behind a group's floating buttons; the group list starts below the status bar so pinned day headings don't slide under the clock; faces overlap less and you're "Me" everywhere; every section heading uses the ruled style; amounts in stat tiles, category rows, group cards and sentences use the money type (`inlineMoney`); Home shows the greeting small and your name large; Groups grammar ("Your group still has balances"), group cards show the full name with faces on the meta line, Just Me has a wallet icon; group headers wrap to two lines; one group hint at a time; Add expense says "₹175 each" once, puts ₹ on the amount's baseline, shows "—" before an amount, and lines up the split percentages; Settle up says "You pay Harish", gives the amount its own line with full-width Remind / Mark paid, drops the duplicate "You pay" card and aligns its links; Insights puts bar labels under the bars, caps bar width, shows an empty state for a quiet period and fits the category rows; Profile's lock switch no longer overlaps its text, the UPI ID has the full width, and the edit drawer stays white; the wrap-up and payment screens draw edge to edge; About's heart has room and the split word stays readable; and old uncategorized expenses can be sorted in one tap (`TripHints.sortable`, `recategorize`).
- **Sync fix:** `ACCESS_WIFI_STATE` and `CHANGE_WIFI_STATE` were capped at API 32 in the manifest, but Nearby Connections needs them on every version, the likely cause of "Splitr needs the Nearby devices permission" on Android 13+. The error now also offers Open settings.

## 1.13

The clean redesign reaches every screen, and what it replaced is gone.

- **Removed:** the animated scenes (`Scenes.kt`), the Settle up lanterns, the Groups string of lights, the time-of-day sky, and the Newsreader font with its licence. The few general helpers they shared (reduce-motion check, easing, light status-bar icons) now live in `Motion.kt`.
- **Add expense:** a header with a round close button; the amount sits on the screen's dark card in large white figures, with the currency symbol in front (tap it for every currency) and one-tap currency pills under the card.
- **Intro:** one dark evergreen screen. "01 / 04" and a bar per slide with Skip at the top, the picture in the middle with a soft green glow, a large white headline and plain text under it, and a white Next or Get started pill. Highlights in the pictures are sage instead of brass.
- **Sheets:** a light header with a grab handle, the icon on a sage disc, a bold title and a round close button; options are white cards with a faint shadow.
- **Dialogs:** the icon on a sage disc with no glow, pill buttons (grey for cancel, evergreen or clay for the main action).
- **Chips:** pills everywhere; selected chips are solid evergreen with bold white text, the rest white with a faint shadow.
- **Insights:** spending by category is a ring in each category's own colour (it was shades of green until v1.14), with the total in the middle.
- **Empty states** no longer show a scene, just the icon on a sage disc.

## 1.12

A clean redesign. The animated scenes are set aside (removed in 1.13).

- **One dark evergreen card per screen** holds the number that matters: your overall balance on Home, where you stand across Groups, a group's balance, what's still to come on Settle up, and what you spent on Insights. Everything else is white cards with a faint shadow on a soft off-white page; no borders.
- **One typeface:** Figtree throughout, bold for figures and titles (replaced by Plus Jakarta Sans in 1.14).
- **A calmer palette:** evergreen with sage tints. Money coming to you is green, money you owe a muted clay.
- **Rounded everything:** pill buttons, pill tabs, round header buttons and round group icons. The bottom bar is white with rounded top corners, the active tab in bold ink, and a solid evergreen + in the middle.
- **Home:** greeting and date with round search and about buttons, the balance card (coming in and going out underneath), four rounded quick actions, then your groups.
- **A group:** back, title (tap to rename) and type underneath; the dark card shows your balance in the group, the spend and your share, and the members. Settle up is a white pill beside the Add expense button.
- **Settle up:** the dark card shows what's left and how much is settled so far; every payment is a clean row you tap to remind, pay by UPI or record. The lanterns are gone.
- **Insights:** the dark card shows the total and the change; the trend is rounded bars, the latest in evergreen. Tap a bar for its expenses.
- **Profile:** a plain header, with your avatar and name on the dark banner of the identity card.

## 1.11

- **Heroes follow the time of day.** Every hero (Home, Groups, Group, Settle up, Insights, Profile, and the small scenes in empty states) is painted in the light of the phone's clock: dawn from 5 AM, day from about 8, dusk from about 4 PM, night from about 7:30 PM. The four looks blend minute by minute, so nothing jumps. The sun rises on the left, crosses the sky and sets behind the hills or into the sea; the moon follows at night.
- **More depth in every scene.** Land fades with distance, a haze sits at the horizon, low sun catches the far ridge, clouds are soft and drift at two speeds, glows breathe, lit windows glow, and a fine grain and vignette finish the picture. A dark scrim behind the words keeps them readable at any hour.
- **One small living detail for each time of day:** mist at dawn, birds by day, windows coming on at dusk, fireflies and the odd shooting star at night. On Profile, the constellation comes out only after dark.
- **The Home greeting follows the clock too:** good morning, good afternoon or good evening.
- Hero amounts that are owed to you or that you owe use slightly lighter blue and orange, so they read on the day sky as well as the night.
- **Home has a new scene: a windmill by a lake.** The sails turn slowly, the windows light up from dusk to morning, and the whole scene is mirrored in the lake. The reflection sways gently, ripples drift across it, and the sun or moon leaves glints on the water. A loose V of birds crosses below the words by day. It follows the time of day like every other hero. The neighbourhood scene is still used for groups of flatmates.
- **Every hero scene is richer**, at the same level as the windmill lake, and all follow the time of day:
  - Groups: a city skyline behind the rooftop terrace, its windows lighting up one by one after dark; a water tank on the roofs; kites and pigeons by day. The string of lights, one bulb per group, still sways.
  - Trip groups: a lighthouse whose beam sweeps the sea after dark, a fishing boat bobbing with its lantern lit, surf washing up the sand, a palm in the breeze, glints on the water.
  - Trek groups: snow on the peaks, a dotted trail up the mountain, a tent and a flickering campfire with smoke curling up, mist at dawn, fireflies at night.
  - Flatmate groups: apartment blocks with balconies, windows lighting up through the evening, washing fluttering on a line, street lamps coming on.
  - Settle up: the bridge and every lantern mirrored in the river, which sways and ripples like the lake.
  - Insights: clouds drifting through the peaks, a river in the valley, and a lantern that walks the chart week by week and rests on this week.
  - Profile: a swing that sways from the tree, a bench, a kite by day; fireflies and your constellation at night.
- **Sample data.** "Explore with sample data first" on an empty Home, or Profile → Try sample data, adds three example groups (a Goa trip with five friends, a shared flat, chai runs) with six weeks of expenses and a payment, so every screen can be tried with realistic numbers. Profile → Remove sample data takes them out completely; groups you made yourself are never touched.
- **Display size.** Profile → Display size: 100%, 90% or 85%. It scales everything in Splitr together (spacing, icons and text), on top of the phone's own display and font settings, and is kept in backups.
- To see another time of day, change the phone's time (turn off automatic time), or set `Daylight.fixedMinutes` in code.

## 1.10

A visual redesign. Nothing about how money is counted has changed.

- **Heroes with scenes:** Home, Groups, each group, Settle up, Insights and Profile open with a full-width hero of the same height, drawn in `ui/components/Scenes.kt`:
  - **Home:** dusk over a neighbourhood. The balance is said once, in words: what's coming in and what's going out.
  - **Groups:** a string of lights with a bulb for each group. A bulb glows while its group has open balances, goes dark once everyone is square, and opens the group when tapped.
  - **Group:** a scene that suits the group's type (the coast for a beach trip, peaks for a trek, a town at dusk for a flat, lights for a night out), with the three numbers sitting on it.
  - **Settle up:** a bridge with a lantern for each payment. Tapping a lantern opens that payment with all its actions. Everyone who owes you is in one card with a single Remind everyone button.
  - **Insights:** the front ridge of the mountains is the spending chart; tap a point to see the expenses behind it.
  - **Profile:** a lone tree under a constellation, with your avatar and name.
- **Calmer motion:** blocks no longer fade and rise in one by one; only the hero scenes move on their own, and motion elsewhere answers a tap. With animations turned off in system settings, scenes stand still.
- **Type:** Newsreader and Figtree replace the system serif and sans.
- **Components:** evergreen segmented controls and selected chips, rounded-square group icons with a tinted status label, a starry header on bottom sheets, a soft glow behind dialog badges, empty groups that show a frame of their scene, notices that drop in with a small bounce, and a brass dot on the active tab.
- **Copy:** sentence case everywhere (no all-caps labels), and meta lines read as plain text ("6 members and 12 expenses") instead of being joined with dots.
- Status-bar icons stay light over the heroes in both themes.
- **Predictive back:** the app opts in (`android:enableOnBackInvokedCallback`), so the back gesture previews where it goes.
- **Large text:** heroes have a minimum height rather than a fixed one, and grow with the system font size so their words never run into the scene.
- **Small text:** the smallest UI style is now 12sp, and the UPI tag 10sp.

## 1.9.2

Joining a group by QR code:
- Scanning the invite with the phone's own camera or Google Lens now opens Splitr and starts joining. Before, nothing happened.
- Bluetooth that's off (Nearby no longer turns it on by itself), or location that's off on Android 12 and older, is now caught. The screen offers a button to turn it on and carries on when you're back. Before, both phones searched forever in silence.
- Each phone's check now always goes ahead of its group data, so the data can't be thrown away and leave the join stuck.
- A brief Bluetooth drop with the right phone is retried, instead of that phone being skipped for good.
- After 20 seconds with no match, the joining phone says what usually helps.
- A phone that's just showing its QR no longer shows errors when someone nearby joins a different group. It also gets a Try again button.
- Group data that can't be read is reported, not silently dropped.
- Join codes are checked before use.

## 1.9

- **Money fixes:**
  - The "every debt" view is exact for bills with several payers.
  - Huge or malformed amounts are rejected.
  - Negative percentages are refused.
  - A removed co-payer still counts.
  - ₹0 and self-payments are refused.
- **Sync fixes:**
  - Co-payers can't be removed by a sync.
  - Damaged transfers are reported instead of "Synced ✓".
  - Exchange rates sync.
  - No false error after a sync finishes.
- **Safer screens:**
  - Double taps can't save twice.
  - Back can't skip two screens.
  - The edit screen stays stable when its expense is deleted.
  - State survives rotation.
- **Privacy:**
  - No location prompt on Android 13+.
  - Privacy policy and data safety in About.
- **Design:**
  - Spacing, type, radius and motion tokens.
  - Sentence case and one term ("payment") throughout.
  - 48dp touch targets.
  - Large-font and tablet layouts.
  - Previews for every screen.
- **Other:**
  - The home-screen widget was removed.
  - 301 unit tests.

---

Made with ♥ for friends.
