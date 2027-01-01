# Changelog

What changed in each ClockCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/ClockCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v0.13.7 (2027-01-01)

Checked before this release was published, with made-up alarms, with builds shrunk like the released one, and without a crash. **On a Samsung Galaxy S9:** updated from 0.13.6 with the app lock on, where a wrong PIN was refused and the right one opened the app; a new PIN, and the lock turned off and on again, with restarts; an alarm with a time typed on its side, its own name of 60 characters, no sound and no vibration, which rang on that minute with its page over the whole screen and was still the same after "Snooze" and a restart; a timer and the stopwatch started, paused and reset; a city found and added; and every setting that stays inside the app changed, and kept after a restart. **On an Android emulator:** the list for the snooze length, in six text sizes on its side and in three upright: opened, an entry tapped, scrolled to its last line and closed with Back. Not tried: sound, vibration and a real fingerprint. The repair for a date that has passed was tested by the app's own unit tests only.

### Fixed
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. ClockCtrl has the same kind of panel; a narrow strip above it stays free now.
- An alarm for one date that is switched on or changed after that date rings at its next time. Before, it could be on without ever ringing.
- More of an alarm's name is shown, and with large text more of a city's name.
- With the phone on its side, the last cities found can be scrolled above the keyboard.
- With large text or the phone on its side, the question about settings that can't be read scrolls to its end, like the other questions.

## v0.13.6 (2026-12-31)

Checked before this release was published, with builds shrunk like the released one that could reach nothing but made-up data, and without a crash. **On a Samsung Galaxy S9:** updated from 0.13.5 with the app lock on, where a wrong PIN was refused, the right one opened the app and a planned alarm stayed planned; and the app lock turned off and on again, with a restart after each; and an alarm whose time was typed with the phone on its side rang on that minute, with its page over the whole screen, and stopped with "Dismiss". **On an Android emulator:** "Forgot PIN?" in German, English, Dutch and French with the largest text, upright and on its side, to its last word; a question with a field and the keyboard open: the typed text stayed in sight with normal and with the largest text, upright and on its side, also when the phone was turned, and "Save" saved it; the time of an alarm typed on its side, also with the largest German text; the label of an alarm typed with the keyboard open, upright and on its side; a new alarm made, with its label, days, sunrise and the sum to solve still there after a new start, and deleted again; all settings changed and still there after a new start; the files with settings and with alarms saved and read into a new installation, added to its alarms and in place of them. **Not tried:** a real finger, and a loud alarm with this version: the test phone was silent.

### Fixed
- **With large text or the phone on its side, a question uses more of the screen and scrolls as a whole,** so that a long one can be read to its end. Buttons that don't fit beside each other stand under each other.
- With the phone on its side, a time is typed instead of set on a clock, which didn't fit the screen.
- With large text, titles get more lines instead of ending in dots.
- **While you type in a question, the field stays in sight and the buttons come right after it.** Before, they were behind the keyboard, with large text and with the phone on its side.
- While a list is open at the bottom of the screen, the letters of the status bar follow a change between light and dark.
- **While you type on a page, the field stays above the keyboard.** Before, a field low on the page of an alarm was behind it, so you typed without seeing it.

## v0.13.5 (2026-12-27)

Checked before this release was published, with made-up, silent alarms. On a Samsung Galaxy S9 with a build like the released one: updated from 0.13.4 with the app lock on, alarms of every kind, a snoozed one, a timer and a stopwatch with laps; all were kept without opening ClockCtrl, an alarm rang on time after Android had ended it, and a wrong PIN was refused; every page was opened; "Forgot PIN?" turned the lock off and kept the alarms. The laps, the alarms and the settings were each saved to a file, and the alarms and settings taken back from it. On an Android emulator, which plays no sound: the same files, also after Android had ended ClockCtrl behind the page for choosing the place; with settings that can't be read no file was written, and an earlier one stayed as it was; files taken back while nothing could be saved: ClockCtrl said so, and nothing was lost; the file with the alarms damaged while ClockCtrl was closed, also with a restart after it: the alarm rang from the second copy before the phone was unlocked for the first time, and ClockCtrl said to check the alarms; both copies damaged: a notification said so before the first unlock, and nothing was lost silently; alarms that couldn't be saved; the lock file and its copy damaged; damaged settings with "Try again" and "Start over", and no export written from them; a pretended fingerprint in Android's own prompt; and "Forgot PIN?" with a real screen lock, which changed nothing until the screen lock was given. **Not tried:** a real finger, "Forgot PIN?" on a phone with a screen lock, a phone with full storage, and a loud alarm with this version.

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- **One damaged file no longer loses your alarms.** When the file with your alarms, timers and cities couldn't be read, ClockCtrl put it aside and went on without any alarm, and said nothing. The file is now saved in two places. If one is damaged, the other is used and ClockCtrl tells you to check your alarms. If both are, a notification and the app itself say that no alarm will ring until you set it again.
- An alarm that can't be saved, for example because the phone's storage is full, says so.
- **A damaged settings file no longer silently turns your settings back to the standard ones.** ClockCtrl now says that it can't read them, with "Try again" and "Start over", and changes nothing meanwhile. Until then "Hide in screenshots" and "Hide in recent apps" count as on, and the app locks at once when you leave it.
- No export is written while the alarms or settings can't be read, and one made after Android ended ClockCtrl while you chose the place has your own settings in it, not the standard ones.
- "Forgot PIN?" only turns the lock off when the settings are really deleted. When that fails, it says so and the lock stays on.
- A setting that can't be saved, for example because the phone's storage is full, says so. Before, the switch only jumped back.
- Turning the lock off is refused when the app locks at that same moment.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.
- After a wrong PIN, some of the keys you had pressed lost their background.
- An export that can't be made leaves no empty file behind.

### Security
- **A damaged lock file no longer opens the app.** Android reads such a file as an empty one, so ClockCtrl took it for "no app lock". The lock is now saved in two places with a checksum. If one is damaged, the other counts and your PIN keeps working. If both are, the app stays locked.

## v0.13.4 (2026-12-24)

Checked before this release was published, with test builds on a Samsung Galaxy S9: updating from 0.13.3 with the app lock on, the right PIN and a second start, in builds shrunk like the released ones. In a debug build: a wrong PIN, the page for a lost key, and the digits with the phone on its side. With stand-ins for the failing key, the finger on the sensor and the phone's screen lock: the key fails, the fingerprint opens the lock and a new PIN is chosen (a made-up city was still there afterwards); the reset when the fingerprint fails too; and the app closed, or ended while the new PIN was being saved, after which the old lock was still there and it could be done again. The old PIN was refused each time. Not tried here: a real fingerprint and a real screen lock.

### Fixed
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. ClockCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again; your alarms, cities and settings stay. Without a fingerprint, the phone's screen lock lets you reset the lock and keep everything. If the secure storage only didn't answer, it says that instead, and it doesn't count as a wrong try.
- With the phone on its side, the PIN digits are next to the dots instead of below the edge of the screen.

### Security
- New keys are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself at the next unlock with the PIN. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v0.13.3 (2026-12-23)

Checked before this release was published, with test builds on a Samsung Galaxy S9 and made-up alarms: two quick taps on "Skip this alarm" for a daily alarm skipped the next day's ring as well in 0.13.2, and only the ring it was shown for in this version. A one-time alarm switches off, and a snoozed alarm rings again and keeps the next day's ring. Updating from 0.13.2 with the app lock on keeps the alarms.

### Fixed
- **"Skip this alarm" never skips the next day's alarm any more.** Tapping the button on an "upcoming alarm" notification twice also skipped the ring after it, and a tap just as the alarm rang could do the same. The button, also on the sunrise page, now only skips the ring it was shown for.

If you tapped it twice before this update, open the alarm and check that it doesn't say the next ring is skipped.

## v0.13.2 (2026-12-22)

Checked on a phone before this release was published: the running stopwatch next to the previous version (processor time over 15 seconds in a release-like build: 5.6 s before, 3.7 s now), and how it looks in four languages, light and dark, with large text and in landscape.

### Changed
- **The running stopwatch asks less of the phone.** It shows tenths while it runs, ten times a second, and the exact hundredths when you pause and in the laps. Each digit is laid out once and keeps its place while it runs.
- **Switches in Settings** have the same icon tile as the other rows.

## v0.13.1 (2026-12-22)

Checked on a spare test phone before this release was published: update over 0.13.0 with alarms set, stopwatch and laps, one and six running timers, the alarm editor, and an alarm that rang (dismissed from its own screen), in four languages, light and dark, large text and landscape.

### Fixed
- **The ringing screen in landscape.** With the phone on its side the Snooze and Dismiss buttons were squashed until their names were gone. The time is now on one side and the two buttons, full size, on the other. The buttons always get their room first, also with very large text or a long label.
- **The stopwatch uses about half the processor time it did while it's on screen.** Every tick made the floating tab bar blur the page again; now the bar only does that when something behind it changes. Running timers are drawn again once a second instead of four times.
- **A new lap stays in view.** With the lap list at its top, a new lap went in just above the visible part.
- **Button names at very large text:** "Réinitialiser" and "Reprendre" beside each other are no longer cut, and long page titles take a second line.
- **Landscape with large text:** the tabs in the side rail scroll when they don't all fit, instead of being squeezed into each other.

### How it's made
- One library less: the blur is ClockCtrl's own code now (the Haze library is gone).

## v0.13.0 (2026-12-22)

Checked on a phone with a debug build before this release was published: alarms set in 0.12.2 still ring after updating to this version without opening the app; a snoozed alarm comes back, with its notification, after the app was force-stopped and opened again, and rings at the snoozed time; the new notice before an alarm with its Skip button for one-time and repeating alarms; tapping the active tab on all four tabs; turning the phone; the stopwatch in landscape and with large text; Dutch, German and French. Measured on a release-like build (old → new): app in the background for a minute with an alarm set 70 → 0 ms of processor time; in the background with the stopwatch running 5100 → 40 ms per 30 s; stopwatch on screen 6450 → 5990 ms per 10 s (main thread 1720 → 1090 ms per 8 s); cold start 549 → 544 ms (median of 5).

### Added
- **A notice before an alarm rings.** Two hours before an alarm (or right away when it rings sooner), a quiet notification shows when it rings, with **Skip this alarm**: for the morning you're up before your alarm. A one-time alarm is switched off; a repeating alarm skips only that ring. Choose 30 minutes, 1 hour, 2 hours or Off under Settings › Alarms › Notice before an alarm. The notice doesn't wake the phone, so it costs no battery; an alarm with a sum to solve shows the notice without the Skip button. It has its own notification channel ("Upcoming alarms"), and the setting is part of settings backups.
- **Tap the tab you're on to go back to the top** of Alarms, Clock, Timer or Stopwatch (the side rail in landscape does the same).

### Fixed
- **A snoozed alarm is no longer lost when the phone restarts.** Android forgets every set alarm on a restart, and ClockCtrl only set the regular alarms again, so an alarm you had snoozed never rang again. Snoozes are now saved: after a restart (also before the first unlock), an app update or a force stop, the snoozed alarm is set again for the same time and its "Snoozed until" notification is back. If the snooze time passed while the phone was off, the alarm rings right after the restart when it would still have been ringing, and shows as a missed alarm otherwise.
- **Turning the phone no longer resets the page you're on.** On phones wide enough for the side rail in landscape, turning the phone went back to the Alarms tab and lost the scroll position and anything typed.
- **A running stopwatch or clock no longer keeps working while the app is in the background.** The on-screen time kept updating up to 25 times a second with the app hidden (about a sixth of a processor core on the test phone); it now stops when the app isn't on screen and continues with the right time when you return. The stopwatch itself and its notification are unaffected.
- **Stopwatch in landscape:** on a phone turned on its side the time and buttons filled the whole height and the laps couldn't be reached. They now scroll together there.
- **Stopwatch with large text:** "Copy laps" and "Save as CSV" each stay on one line (the second moves under the first) instead of breaking in the middle of a word.
- **Long texts in status chips and card headers** end in "…" instead of being cut off mid-letter, and the selected tab's name in the bar is shown whenever it fits (it could stay hidden after the bar had been narrow once).
- **Landscape:** the labels in the side rail keep a margin and never run into the edge.

### Changed
- **The running stopwatch asks less of the phone.** Only the time itself is redrawn on each tick; the rest of the page is no longer laid out again 25 times a second.

### Security and privacy
- **The keyboard is asked not to learn** from what you type in ClockCtrl (alarm and timer names).
- **Releases are signed with APK Signature Scheme v3** as well as v2 (same key, so it installs as a normal update), and every build now checks the app's permission list, its libraries against known vulnerabilities, and that the app writes nothing to the system log.

## v0.12.2 (2026-12-15)

Checked on a phone with a debug build before this release was published: alarms (set, scheduled, deleted), timers and their notification, the stopwatch with laps, the world clock, rapid Back, the app being closed by Android in the background, large text and display size, landscape, light theme and every language.

### Fixed
- **Back tapped twice quickly** (on Settings or the profile page) no longer closes the main screen too: it used to leave an empty screen with only the tab bar until you switched tabs.
- **Switch explanations in Settings are never cut short.** With larger text or a longer translation (for example the app lock's explanation in French) they ended in "…" after three lines; they now show in full.

### Changed
- **Large text and display size:** the tab bar keeps every tab at full size and shows the selected tab's name only when it fits whole, and the "No alarms" message scrolls instead of being cut off when it doesn't fit above the tab bar.
- **Landscape:** screens keep clear of side navigation buttons and the camera cutout on phones that have them at the side.

### Documentation
- README: screenshots.

## v0.12.1 (2026-12-15)

The new position of the tab bar was checked on a phone with a debug build before this release was published; the rest is built and checked by CI.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v0.12.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** At 13:37 the clock shows a small "leet 😎" label, and stopping the stopwatch at exactly 10.00 seconds gives you a golden celebration.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v0.11.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v0.10.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn clock face on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own teal, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v0.9.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v0.9.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The status bar is no longer black.** The app asked Android to paint the status bar (and the navigation bar) a solid colour, which your phone draws over the app. Both are now see-through, so the accent glow carries on behind the clock and icons, and the gesture bar sits over the app instead of a black strip.
- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v0.9.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The Pulse ring on the main screen.** The Clock tab shows the time here inside a glowing ring that fills as the hour goes by (or the minute, with seconds on), with the date and your next alarm under it.
- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v0.8.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "ClockCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v0.7.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **"Colour from wallpaper" now reaches every control.** With the switch on, standard controls such as loading spinners, text cursors and selections, sliders and date or time pickers also take your wallpaper's colour instead of staying in ClockCtrl's own colour.

## v0.7.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets ClockCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "ClockCtrl" small and grey instead of the capitalised wordmark.
- **Main buttons are white pills** (black in light mode), like in the other Ctrl apps.

## v0.6.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** ClockCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** ClockCtrl's accent is now teal instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint teal glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v0.5.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Stop works on a finished timer again.** When two timers ended close together, or an alarm went off while a timer was ringing, the first timer stayed on "Done" on the Timer tab and its Stop button did nothing (only Reset, +1 min or Delete cleared it). The same happened when Android closed ClockCtrl while a timer was ringing. Now a ringing timer that gets taken over by another timer or an alarm is put back to its starting length, just like pressing Stop, and Stop on a timer that shows "Done" always resets it, also when nothing is ringing any more.
- **Alarms are never wiped by a damaged file.** If the file that holds your alarms, timers and cities could ever not be read (damaged, or written by a future version), ClockCtrl used to start with an empty list and then save that empty list over it. Now it first moves the unreadable file aside as `clock.unreadable-<time>.json` in the app's storage, so nothing is overwritten. You would still see an empty list in that case, but the old file is kept.

### Changed

- **The alarm editor reacts faster while you type a label.** The name of the alarm sound is looked up once when the sound changes, instead of again on every key press and every switch you flip.

## v0.5.1 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **AM/PM in your language.** With the phone set to 12-hour time, alarm times always showed "AM" and "PM". They now use the phone language's own markers (for example "a.m."/"p.m." in Dutch).

## v0.5.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **ClockCtrl in French and German, following the phone's language.** Every screen, message and setting now also comes in French (polite "vous" form) and German (informal "du"), next to English and Dutch. Android's per-app language setting (Settings > Apps > ClockCtrl > Language) now offers all four. Translated by Claude and checked by script for missing strings and placeholders; not yet read through by a native speaker or run on a phone.

## v0.4.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **A running timer in the status bar (Android 16 Live Updates).** On phones with Android 16's Live Updates (Android 16's first minor release, API level 36.1, and later), a running timer's notification asks to be shown as a Live Update: its countdown appears as a chip in the status bar and at the top of the lock screen, counting down by itself, the same way as the countdown in the notification. Paused timers are ordinary notifications. On older Android versions, or when Live Updates are off for ClockCtrl, the timer notification is exactly as before. **Settings → Timers → Timer in the status bar** shows whether it's on and opens Android's setting for it. This needs a new install-time permission, `POST_PROMOTED_NOTIFICATIONS` (no prompt).
- **Lap export.** With laps on the stopwatch, **Copy laps** copies them as text (lap, lap time, total) and **Save as CSV** saves them as a CSV file in a place you pick, oldest lap first, times as h:mm:ss.cc.
- **Alarm export and import.** **Settings → Export and import → Export alarms** saves all your alarms (time, days or date, label, sound, vibration, sunrise and dismiss sum) as a JSON file. **Import alarms** reads such a file and says how many alarms it has and how many you have now; **Add** sets them up next to yours, **Replace** deletes yours first. Every imported alarm is set with Android like an alarm you made yourself. A one-time alarm whose date has passed comes in switched off, and an alarm sound that doesn't exist on this phone becomes the default alarm sound. Files that aren't a ClockCtrl alarms file, have impossible values or come from a newer version are refused.
- **Settings export and import.** **Export settings** saves the snooze length, silence after, gradual volume, timer vibration, first day of the week, seconds on the clock, Hide in screenshots / Hide in recent apps and your world clock cities. **Import settings** says what it will replace and asks first. It never touches the app lock or its PIN, can only turn Hide in screenshots and Hide in recent apps on (never off), and leaves your alarms, timers and timer sound alone; cities with a time zone this phone doesn't know are skipped.

- **ClockCtrl in Dutch.** When your phone is set to Dutch, ClockCtrl shows everything in Dutch (informal "je"), including its notifications, notification channels and the ringing screen; in any other language it stays English. There is no language setting in the app: it follows the phone. The app name and the h/m/s on the timer keypad stay as they are.

### Project

- **Tests** for reading and checking alarms and settings files and for the lap export (`BackupTest`). The parts that don't need the JSON library were run on a computer with the Kotlin compiler; CI builds the app but doesn't run the tests.

- **Checksum list regenerated without the old entries.** `gradle/verification-metadata.xml` was regenerated on CI with the fixed workflow and committed exactly as printed (its SHA-256 matches the log). It now lists only the 378 components the build downloads today; the leftovers from earlier library and build-tool versions are gone.
- **The checksum list no longer collects old entries.** The hand-started workflow that regenerates `gradle/verification-metadata.xml` used to add the new checksums to the existing file, so entries for library versions that are no longer used stayed in it. It now clears the old entries first and writes only what the build uses, and prints the file's SHA-256 so the copy that gets committed can be checked against the log. Nothing in the app changes.
## v0.3.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Changed

- **The alarm screen no longer waits for the alarm sound to be opened.** When an alarm or timer goes off, ClockCtrl used to open the sound file first and only then get on with showing the ringing screen; a slow sound file (a large one, or storage that is still waking up after a restart) held everything up, and one that never finished opening could freeze the app with no sound at all. The sound file is now opened in the background. The sounds are still tried in the same order (your chosen sound, the phone's alarm sound, the standard alarm sound, the ringtone) and the first one that opens plays, exactly as before; the phone is kept awake the whole time.
- **Newer build tools and libraries; nothing changes in how ClockCtrl looks or works.** ClockCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: AndroidX Activity 1.10.1 → 1.13.0, Core 1.16.0 → 1.18.0, Lifecycle 2.9.1 → 2.10.0, Navigation 2.9.1 → 2.9.8, DataStore 1.1.7 → 1.3.0, kotlinx.serialization 1.9.0 → 1.13.0 and kotlinx.coroutines 1.10.2 → 1.11.0. No library was added, and the app is still Google-free and offline (CI checks both).
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions ClockCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. ClockCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Fixed

- **An alarm can no longer stay silent because its sound won't open.** If no sound is playing 2 seconds after the alarm went off, the built-in beep starts on the alarm volume and keeps going until the sound file is ready (the sound then takes over) or, when it never is, for as long as the alarm rings. As before, the beep also starts straight away when none of the sound files can be opened.
- **If the alarm sound breaks while it is ringing** (for example because Android's media service restarts), the built-in beep takes over instead of the alarm going quiet.

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Builds are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. Nothing in the app itself changed for this.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause, reproduced on DateCtrl: with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the code scan start from a clean Gradle home, and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven. Dependency verification itself is unchanged and as strict as before.
- The new build-and-sign path has run for ordinary builds only. ClockCtrl's release job (publishing) has not run with it yet; the next real release is its first use here.

## v0.2.1 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The phone is now kept awake while an alarm or timer rings.** ClockCtrl already had Android's "prevent phone from sleeping" permission for this, but never used it, so with the screen off the phone could doze off while ringing: the sound growing louder, the built-in beep that plays when no sound file can be opened and the "stop after so many minutes" limit all depend on the phone staying awake. ClockCtrl now holds a wake lock from the moment the alarm goes off (including the short moment before the ringing starts) until you snooze or stop it or the ring time runs out. Android releases it by itself one minute after the ring time limit at the latest, so it can never be left on.

### Changed

- **Smoother stopwatch.** While the stopwatch runs, only the running time is redrawn 25 times a second; the lap list and the buttons are left alone, and the fastest and slowest lap are worked out when a lap is added instead of on every tick. With many laps this saves a lot of work and battery.
- **Stopwatch buttons respond at once.** Start, Pause, Lap and Reset on the Stopwatch tab no longer wait for the phone's storage before the screen reacts: the change shows immediately and is saved a moment later in the background. Alarms and timers, and the stopwatch buttons in the notification, are still saved straight away as before, and a background save always writes the newest data, so it can never undo a later change to an alarm or timer.
- **The Timer tab** no longer re-sorts the timer list four times a second.
- **Add city opens without a stutter.** The list of some 400 cities and their time zone names is put together in the background; it appears a moment after the screen opens.
- **Opens with your settings already in place.** ClockCtrl now waits a few milliseconds (half a second at most) for your saved settings before it draws its first screen, so the clock no longer shows for a moment without seconds, or with the wrong first day of the week, and then changes. The ringing screen is not affected and shows at once, as before.

### Privacy

- **"Hide in screenshots" is on from the very first frame.** The app's window now starts hidden from screenshots and screen recordings, and that is lifted only once your saved settings say the switch is off. Before, the protection was switched on a few frames after the app opened.

## Project updates (2026-11-19)

### Project

- **The weekly code scan no longer fails at random.** CodeQL has to watch the app being compiled, but its build could take the compiled code from Gradle's build cache instead, and then the scan stopped with "CodeQL detected code written in Java/Kotlin but this run didn't build any of it" (and GitHub mailed a failed run). The scan's build now runs with `--no-build-cache`, so the code is always compiled. No app changes, so no new version.

## v0.2.0 (2026-11-13)

Two new ways to wake up, both set per alarm under **Waking up** when you add or change an alarm.

### New

- **Sunrise alarm.** Choose 5, 10, 15 or 30 minutes and, that long before the alarm, ClockCtrl shows a full-screen page over the lock screen that slowly turns from a deep warm red through orange to bright white while the screen brightens. It's silent; at the alarm time the alarm rings as usual and its sound fades in (over at least 30 seconds, even with "Gradually louder" off). If you're using the phone when the sunrise starts, it doesn't take over the screen: a quiet notification shows instead, and tapping it opens the sunrise. The sunrise follows Do Not Disturb the same way alarms do, works before the phone is unlocked after a restart, and stops by itself if you switch the alarm off, skip it, change it or delete it. Already awake? **I'm awake** on the sunrise page (or **Skip this alarm** in the notification) skips that ring; a repeating alarm rings as usual next time.
- **Solve a sum to dismiss.** Choose Easy (like 7 + 12), Medium (like 47 + 36 or 7 × 8) or Hard (like 7 × 14 + 38). When the alarm rings, Dismiss shows the sum with a large number keypad; Snooze is still one tap, and so are the volume keys. After 3 wrong answers you get a new sum, so you're never stuck. The alarm keeps ringing at your alarm volume while you solve it and still goes quiet after your "Silence after" time. TalkBack reads the sum aloud ("What is 7 plus 12?"), your answer and whether it was right. With a sum, the Dismiss buttons on the ringing and snoozed notifications are left out (Snooze stays; you can still switch the alarm off in the app), skipping from the sunrise needs the sum too, and "dismiss alarm" from an assistant or another app shows the alarm screen instead of dismissing it.
- The alarm list shows "Sunrise" and "Sum to dismiss" under alarms that use them.

## v0.1.7 (2026-11-13)

A small security update. Alarms, timers and everything else work as before.

### Security

- **Safer alarms from other apps.** When another app or a voice assistant sets an alarm and asks for a particular sound, ClockCtrl now only accepts a shared sound (such as one from your ringtone list). A file path, web address or malformed value is ignored and the alarm rings with your phone's alarm sound instead, so another app can't make ClockCtrl open its own files or set an alarm with a sound it can't play.
- **Checked build tools.** The build now checks the Gradle download against its published checksum, so a tampered build tool can't slip into a release.

## v0.1.6 (2026-11-12)

### Fixed

- **The alarm's label is readable in the dark theme.** On the screen that shows while an alarm or timer rings, the label under the time was drawn in black, so on the dark background you could hardly see it. Text now takes its colour from the theme everywhere in the app: light on the dark background, dark on the light one.

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters ClockCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.

## v0.1.5 (2026-11-05)

ClockCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so ClockCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## v0.1.4 (2026-11-05)

Confirmations are readable by accessibility apps again.

### Fixed

- "Can't be undone" confirmations (such as deleting an alarm) can be read again by apps that use accessibility, such as automation apps. 0.1.3 hid them from those apps; now only the lock screen, the PIN screens and "Forgot PIN?" are hidden from them. Other apps' floating windows are still kept off these confirmations, and screen readers such as TalkBack keep working everywhere.

## v0.1.3 (2026-11-05)

A security update for the app lock and for requests from other apps. Nothing changes in how you use ClockCtrl.

### Security

- **No floating windows over the app lock.** While the lock screen, a PIN screen (turning the lock on or off, changing the PIN), "Forgot PIN?" or a delete or reset confirmation is showing, other apps' floating windows (chat heads, bubbles, overlays) are hidden on top of ClockCtrl (Android 12 and newer), so no app can draw over the PIN pad or trick you into tapping a button. They come back as soon as that screen closes, and everywhere else in the app they keep working. The ringing alarm and timer screen is unchanged. This uses a new permission, "Hide other apps' floating windows", which Android grants at install without asking.
- **Lock and PIN screens are hidden from apps that misuse accessibility.** On Android 14 and newer, the same screens are marked sensitive, so only real accessibility tools such as screen readers (TalkBack) can read them, not other apps that use the accessibility API to watch the screen.
- **Stricter requests from other apps.** On Android 16 and newer, other apps can only open ClockCtrl in the ways it offers (the launcher, "Set an alarm", "Set a timer" and "Show alarms" from other apps and assistants). A request aimed directly at a part of ClockCtrl that doesn't accept it is now refused by Android.

### Project

- **Check a download:** the release notes now list the APK's SHA-256 checksum, and the APK has a signed build provenance attestation: `gh attestation verify ClockCtrl-v0.1.3.apk -R VoidedKN0X/ClockCtrl` proves it was built by this repo's build workflow from the tagged commit. The signing certificate fingerprint in the README still applies.
- **Checked dependencies:** the build now checks every library and Gradle plugin it downloads against the SHA-256 checksums in `gradle/verification-metadata.xml`, and stops if one doesn't match.
- README: the new permission is in the permissions table, with a "Check a download" note and how dependency verification works.

## Project updates (2026-11-05)

### Project

- **Release checks:** from the next release, the release notes list the APK's SHA-256 checksum, and every release APK gets a signed build provenance attestation, so anyone can check with `gh attestation verify` that it was built by this repo's workflow from the tagged commit.
- **Workflow security:** a new zizmor check scans the GitHub Actions workflows on every change to them, and every workflow now starts with no permissions, giving each job only what it needs.
- **Code scanning:** CodeQL scans the code every week and on every app change; results go to the repo's Security tab.
- **Dependency checksums:** a new manual workflow writes the SHA-256 checksums of every library and Gradle plugin the build downloads, ready for the build to check them in the next release.

## v0.1.2 (2026-11-05)

A small security update for the app lock. Alarms, timers, cities and settings are unchanged.

### Security

- **"Forgot PIN?" now asks for your phone's screen lock.** Before, anyone holding your unlocked phone could tap "Forgot PIN?" on the lock screen and turn ClockCtrl's app lock off without knowing the PIN. Now the reset first asks for your phone's own PIN, pattern, password or fingerprint. If you cancel or it fails, nothing is reset. If your phone has no screen lock at all, the reset works as before.

## v0.1.1 (2026-11-05)

A small hardening update. Alarms, timers and settings are unchanged.

### Privacy

- **No debug logging in release builds.** Debug, verbose and info messages from the libraries ClockCtrl uses are now stripped from the app, so nothing can end up in the phone's system log. ClockCtrl's own code already logged nothing.

### Project

- The build now also checks that the Gradle wrapper is an official Gradle release before building.
- `.gitignore` also covers `google-services.json`, so it can't be committed by accident.
- README: every permission in the app is listed with its Android name and what it's for, including the "dynamic receiver" permission AndroidX adds, and the Ctrl series list now has all 28 apps.

## v0.1.0 (2026-11-05)

The first release of ClockCtrl: a private, offline clock app in the Ctrl series, made to replace your phone's clock app on any Android 13+ phone.

### New

- **Alarms** that ring once or on the days you choose, with a label, their own sound or silent, and vibration on or off. Each alarm shows how long until it rings, and the Alarms tab shows the next one.
- **Skip the next ring** of a repeating alarm without turning it off; it repeats as usual after that.
- **Reliable ringing:** alarms ring at alarm volume through Do Not Disturb, over the lock screen, after a restart even before you unlock, and are set again after a time zone or clock change.
- **Ringing screen** with Snooze and Dismiss (the volume keys snooze). A snoozed alarm shows a notification with the time it rings again and a Dismiss button.
- **Missed alarm notification** when an alarm stops ringing on its own after the time set in Settings.
- **Warnings** at the top of Alarms when notifications, full screen notifications or exact alarms are off, with one tap to fix them.
- **World clock:** your local time, date and next alarm, plus cities you add from every time zone Android knows, with today/tomorrow and the time difference.
- **Timers:** type hours, minutes and seconds or tap a preset (1 to 30 minutes), run several at once, pause, resume, add a minute, reset, name and delete them. Running timers show a live countdown in the notification.
- **Stopwatch** with laps, the fastest lap in violet and the slowest in red, and a notification with Pause, Lap and Reset while it runs.
- **Settings:** snooze length, silence after, gradually louder alarms, the first day of the week, timer sound and vibration, and seconds on the clock.
- **Works with other apps:** "Set alarm", "Set timer", dismiss and snooze from other apps and assistants, and the alarm icon in the status bar opens your alarms.
- **App lock** with its own PIN (at least 6 digits) and optional fingerprint unlock; ringing alarms and timers can always be stopped without it. **Hide in screenshots** and **Hide in recent apps**, both off by default.
- **Ctrl / Signal look** in dark and light, following your phone's theme, with layouts for phones, tablets and foldables.
