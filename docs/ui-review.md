# Splitr UI review

How Splitr measures against three published skill sets, what was fixed in v1.14, what is still open, and
a brief that any AI (or person) can follow to test the app.

Sources studied:

- **android-skills** (rcosteira79): `android-ux` (Material 3 compliance audit, motion tokens, reduced
  motion), `compose` (animation, deprecated patterns, accessibility, performance references).
- **mobile-app-ui-design** (ceorkm): visual hierarchy, 60/30/10 colour, 8-point grid, type limits,
  soft tinted shadows, empty states, smarter search, peak-end emotional design, finance conventions.
- **claude-android-ninja** (Drjacky): accessibility, Compose, theming and security quick rules.

Splitr has its own design system (`C` colours, `T` type, `Radius`, `Space`, `Dur`) instead of raw
`MaterialTheme` roles. The audit below reads "theme token" as "one of Splitr's tokens"; using them is
the point, and it is how light and dark stay in step.

## Audit (Material 3 compliance categories, adapted)

| # | Category | Score | Notes |
|---|---|---|---|
| 1 | Colour tokens | Pass | Shared tinted shadows and the hero accent are in `C`. Green and clay still distinguish money in and out. |
| 2 | Typography | Partial | Shared controls use the existing scale. Baseline checked at 200% and high-impact labels reflow. Dense chart labels and untouched screen-specific overrides remain. |
| 3 | Shape | Partial | Fields and inset cards use 16dp, compact cards 22dp, standard panels 24dp and heroes 28dp. Older bespoke shapes remain. |
| 4 | Elevation and surface | Pass on audited hero cards | Teal shadows in light and a tinted border in dark. The halftone remains on the hero. |
| 5 | Components | Pass | Material 3 and the project's shared components. |
| 6 | Layout and spacing | Partial | Major actions and data rows reflow at large font sizes. Dense timeline, filter and report views still need a pass. |
| 7 | Navigation | Pass on audited routes | Tab labels fit at 200%. The Home and Groups routes use a shared-card transition with a page fade. |
| 8 | Motion | Partial | Fixed the intro crash on the last easing frame. Key flows have recorded evidence, with a Pixel 7 API 35 rerun. Frame performance and physical haptics remain open. |
| 9 | Accessibility | Partial | Added named controls, heading semantics, and larger targets in audited areas. Remaining work includes chart and calendar targets and a complete spoken TalkBack pass. |
| 10 | Theming consistency | Partial | Both appearances checked on the emulator. Complete contrast measurements and the longer state matrix remain open. |

### Design skill checks

| Check | Result |
|---|---|
| One focal point per screen | Yes: the dark hero card with one large number |
| Values bigger than labels | Yes: amounts use the money type, labels are small and muted |
| 60/30/10 colour | Neutral page, ink text, teal reserved for actions and the hero |
| Monospaced figures for money | Yes: tabular figures everywhere money shows |
| Empty states guide and offer an action | Yes on every screen; Insights, Groups and Just me reworked |
| Smarter search | Fixed: an empty search now offers "Try searching" chips from your most-logged titles |
| Thumb zone | Add expense in the centre of the nav bar; Settle up and Add expense pinned at the bottom of a group |
| Peak moment | Payment recorded (tick animation), Trip wrap-up card |
| Finance conventions | Calm palette, clear balances, privacy stated (Only on this phone, Block screenshots) |

### Security and privacy (ninja quick rules)

- Cloud backup excluded for all data; device-to-device transfer allowed; encrypted `.splitr` backups.
- App lock and Block screenshots (`FLAG_SECURE`).
- Open: mark balances with `semantics { sensitiveData = true }` once the Compose BOM is raised to a
  version that has it (Compose UI 1.8+; the project is on BOM 2024.12.01, Compose 1.7).

## Applied in this pass

- Motion: `Dur` on the Material 3 ladder, with new `Emphasis`, `Reveal`, `Count` and `Lead` tiers;
  15 raw durations replaced.
- Current APIs: `collectAsStateWithLifecycle()` (MainActivity, Notices); `mutableIntStateOf` for the
  group tab.
- Shadows tinted to the teal ink instead of the old green.
- 48dp minimum on small text links: See all, Fewest payments switch, the Add UPI ID links.
- Polite live regions: sync status pill, Add expense status line.
- Plural for "Synced with N phones" (was a hard-coded English "device/devices").
- Search suggestions when the box is empty.
- 132 corner radii moved to `Radius` tokens.

## Still open (ranked)

1. **Finish large-font and target checks.** Start with the chart, calendar and time controls, then the Groups metadata, report previews and Sync bottom status.
2. **Continue 8-point spacing and type cleanup.** Consolidate the remaining 13–18sp overrides into `T` styles. Use the new 16dp and 22dp shape tokens in untouched fields and compact cards.
3. **Complete the device matrix.** Finish the remaining empty-state variants and the spoken TalkBack walkthrough. Use a second device for real Sync outcomes.
4. **Sensitive data.** Mark balances sensitive when the project moves to a Compose version that supports the semantics property. The current BOM remains 2024.12.01.
5. **Automated screenshot tests.** Add repeatable light, dark and large-font snapshots for shared controls and the screens tracked in the audit.
6. **Baseline profile.** Measure startup, first scroll and shared transitions.

## Brief for an AI tester

Run this in a fresh session, so the reviewer hasn't seen how the screens were built.

1. Build and install the debug app on an emulator (Pixel 7 size, Android 14). Add sample data from
   Profile → Your data → Try sample data, or import a real group file.
2. Visit every screen: Home, Groups, a group (Expenses and Balances), the ⋯ menu, Members,
   Settle up, Remind, Share report, Trip wrap-up, Add expense (each split method), Insights (every
   period and space), Search, Activity, Sync & invite, Join a group, New group, Profile, About.
3. For each, capture light and dark, at 100% and at the largest system font size.
4. Record screen video of: opening a group from Home, adding an expense, recording a payment, switching
   Insights periods, and opening and closing a sheet.
5. Turn on TalkBack and walk Home, a group and Settle up. Note anything read twice, unlabelled, or in an
   odd order.
6. Watch Logcat for crashes and `VerifyError`s.
7. Score each screen against the audit table and design checks above. Report:
   - bugs (clipped or overlapping text, wrong colours in dark, crashes) with screenshots;
   - inconsistencies between screens (radii, spacing, type, icon weight);
   - motion that is janky, too slow or inconsistent;
   - premium improvements, ranked by impact and effort.
