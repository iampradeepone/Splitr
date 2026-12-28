package app.splitr.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Line icons (24 × 24, round strokes, 1.5 weight). Tinted by Icon(). */
private fun line(name: String, vararg paths: String, width: Float = 1.5f): ImageVector {
    val b = ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    for (d in paths) {
        b.addPath(
            pathData = addPathNodes(d),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return b.build()
}

/** Solid shapes: the selected tab's icon and the sparkle. Tinted by Icon(). */
private fun solid(name: String, vararg paths: String): ImageVector {
    val b = ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    for (d in paths) b.addPath(pathData = addPathNodes(d), fill = SolidColor(Color.Black))
    return b.build()
}

private fun circle(cx: Float, cy: Float, r: Float) =
    "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0"

object Ic {
    // Filled forms for the selected tab
    val HomeFill = solid("homefill", "M3 10.6 12 3l9 7.6V20a1.5 1.5 0 0 1-1.5 1.5H15v-6H9v6H4.5A1.5 1.5 0 0 1 3 20z")
    val UserFill = solid("userfill", circle(12f, 8f, 4.5f), "M3.5 21.5a8.5 8.5 0 0 1 17 0z")
    val ChartFill = solid("chartfill", "M4.2 10h1.6A1.2 1.2 0 0 1 7 11.2v7.6A1.2 1.2 0 0 1 5.8 20H4.2A1.2 1.2 0 0 1 3 18.8v-7.6A1.2 1.2 0 0 1 4.2 10z", "M11.2 4h1.6A1.2 1.2 0 0 1 14 5.2v13.6a1.2 1.2 0 0 1-1.2 1.2h-1.6a1.2 1.2 0 0 1-1.2-1.2V5.2A1.2 1.2 0 0 1 11.2 4z", "M18.2 12h1.6a1.2 1.2 0 0 1 1.2 1.2v5.6a1.2 1.2 0 0 1-1.2 1.2h-1.6a1.2 1.2 0 0 1-1.2-1.2v-5.6a1.2 1.2 0 0 1 1.2-1.2z")
    val GroupsFill = solid("groupsfill", circle(9f, 7.5f, 4f), "M1.5 20.5a7.5 7.5 0 0 1 15 0z", "M15.5 3.6a4 4 0 0 1 0 7.8z", "M17.5 13.6a7.5 7.5 0 0 1 5 6.9h-4.4a9.4 9.4 0 0 0-.6-6.9z")
    // The selected tab icons in parts, so each part can move on its own when a tab is tapped (v1.24)
    val HomeRoof = solid("homeroof", "M12 1.9 22.6 10.8l-1.3 1.6L12 4.6l-9.3 7.8-1.3-1.6z")
    val HomeBody = solid("homebody", "M4.5 12.4 12 6.1l7.5 6.3V20a1.5 1.5 0 0 1-1.5 1.5H15v-6H9v6H6a1.5 1.5 0 0 1-1.5-1.5z")
    val UserHead = solid("userhead", circle(12f, 8f, 4.5f))
    val UserBody = solid("userbody", "M3.5 21.5a8.5 8.5 0 0 1 17 0z")
    val GroupsFront = solid("groupsfront", circle(9f, 7.5f, 4f), "M1.5 20.5a7.5 7.5 0 0 1 15 0z")
    val GroupsBack = solid("groupsback", "M15.5 3.6a4 4 0 0 1 0 7.8z", "M17.5 13.6a7.5 7.5 0 0 1 5 6.9h-4.4a9.4 9.4 0 0 0-.6-6.9z")
    val BarLeft = solid("barleft", "M4.2 10h1.6A1.2 1.2 0 0 1 7 11.2v7.6A1.2 1.2 0 0 1 5.8 20H4.2A1.2 1.2 0 0 1 3 18.8v-7.6A1.2 1.2 0 0 1 4.2 10z")
    val BarMid = solid("barmid", "M11.2 4h1.6A1.2 1.2 0 0 1 14 5.2v13.6a1.2 1.2 0 0 1-1.2 1.2h-1.6a1.2 1.2 0 0 1-1.2-1.2V5.2A1.2 1.2 0 0 1 11.2 4z")
    val BarRight = solid("barright", "M18.2 12h1.6a1.2 1.2 0 0 1 1.2 1.2v5.6a1.2 1.2 0 0 1-1.2 1.2h-1.6a1.2 1.2 0 0 1-1.2-1.2v-5.6a1.2 1.2 0 0 1 1.2-1.2z")
    /** Splitr's four-pointed star: hero decoration and success moments. */
    val Star4 = solid("star4", "M12 1.5c.6 5.6 4.9 9.9 10.5 10.5-5.6.6-9.9 4.9-10.5 10.5C11.4 16.9 7.1 12.6 1.5 12 7.1 11.4 11.4 7.1 12 1.5z")
    val Back = line("back", "M15 6l-6 6 6 6")
    val Close = line("close", "M6 6l12 12M18 6 6 18")
    val Eye = line("eye", "M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z", "M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6Z")
    val EyeOff = line("eye_off", "M3 3l18 18", "M10.6 5.1A10 10 0 0 1 12 5c6.4 0 10 7 10 7a17 17 0 0 1-3.2 4.1", "M6.6 6.6C3.9 8.4 2 12 2 12s3.6 7 10 7a9.6 9.6 0 0 0 5.4-1.6", "M9.9 9.9a3 3 0 0 0 4.2 4.2")
    val Backspace = line("backspace", "M21 5H9l-6 7 6 7h12V5Z", "M17 9l-5 6M12 9l5 6")
    val Plus = line("plus", "M12 5v14M5 12h14")
    val Info = line("info", circle(12f, 12f, 9f), "M12 11v6", "M12 7.6v0.1")
    val Chart = line("chart", "M4 20V10M10 20V4M16 20v-7M22 20H2")
    val Pie = line("pie", "M21 12A9 9 0 1 1 12 3v9z", "M15 3.5A9 9 0 0 1 20.5 9H15z")
    // Android's share mark, three joined dots (v1.30): the arrow out of a tray read as Upload
    val Share = line("share", circle(18f, 5f, 3f), circle(6f, 12f, 3f), circle(18f, 19f, 3f), "M8.6 13.5l6.8 4M15.4 6.5l-6.8 4")
    val SendVia = line("sendvia", circle(18f, 5f, 3f), circle(6f, 12f, 3f), circle(18f, 19f, 3f), "M8.6 13.5l6.8 4M15.4 6.5l-6.8 4")
    val Settle = line("settle", "M4 8h15M15 4l4 4-4 4M20 16H5M9 12l-4 4 4 4")
    val UsersPlus = line("usersplus", circle(9f, 8f, 4f), "M2 21c0-4 3-6 7-6s7 2 7 6M19 8v6M16 11h6")
    val Home = line("home", "M3 11 12 4l9 7v9a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z")
    val User = line("user", circle(12f, 8f, 4f), "M4 21c0-4 3.6-6 8-6s8 2 8 6")
    val Sun = line("sun", circle(12f, 12f, 4f), "M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4")
    val Mountain = line("mountain", "M2 20 9 8l4 6 3-4 6 10z")
    val Food = line("food", "M7 3v18M4 3v5a3 3 0 0 0 6 0V3M18 21V3c-2.5 0-4 2.5-4 7s1.5 5 4 5")
    val Party = line("party", "M4 20l4-12 8 8z", "M14 4l1 2M19 5l-2 2M20 10h-2M11 3v2")
    val Dots = line("dots", "M5 12h.01M12 12h.01M19 12h.01", width = 3.2f)
    val Calendar = line("calendar", "M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z", "M3 10h18M8 3v4M16 3v4")
    val ChevronDown = line("chevdown", "M6 9l6 6 6-6")
    val Replay = line("replay", "M3 12a9 9 0 1 0 3-6.7L3 8", "M3 3v5h5")
    val Check = line("check", "M5 12l5 5 9-10")
    val Pause = line("pause", "M9 5v14", "M15 5v14")
    val Play = solid("play", "M8 5.5v13a1 1 0 0 0 1.5.9l10.4-6.5a1 1 0 0 0 0-1.8L9.5 4.6A1 1 0 0 0 8 5.5z")
    val Trash = line("trash", "M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13")
    val Lock = line("lock", "M7 11h10a2 2 0 0 1 2 2v6a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2v-6a2 2 0 0 1 2-2z", "M8 11V8a4 4 0 0 1 8 0v3")
    val Sparkle = line("sparkle", "M12 3l1.8 4.6L18.5 9l-4.7 1.4L12 15l-1.8-4.6L5.5 9l4.7-1.4z", "M19 15l.8 2 2 .8-2 .8-.8 2-.8-2-2-.8 2-.8z")
    val Download = line("download", "M12 3v12M7 10l5 5 5-5", "M5 21h14")
    val Import = line("import", "M3 7V5a2 2 0 0 1 2-2h2M17 3h2a2 2 0 0 1 2 2v2M21 17v2a2 2 0 0 1-2 2h-2M7 21H5a2 2 0 0 1-2-2v-2", "M7 12h10")
    val Fingerprint = line("finger", "M12 11c0 3-1 5.5-2.5 7.5M8.5 8.5A4.5 4.5 0 0 1 16.5 11c0 2-.3 3.8-1 5.5M5 13c.3-4.5 3-8 7-8s7 3.2 7 7.5c0 1.2-.1 2.3-.3 3.4")
    val Bell = line("bell", "M6 9a6 6 0 0 1 12 0c0 6.5 2.5 8.5 2.5 8.5h-17S6 15.5 6 9", "M10.3 20.5a2 2 0 0 0 3.4 0")
    val Export = line("export", "M12 3v12M7 8l5-5 5 5", "M4 15v4a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-4")

    val WifiOff = line("wifioff", "M2 8.5a15 15 0 0 1 4.2-2.6M10.2 5.1A15 15 0 0 1 22 8.5M5 12a10 10 0 0 1 3.6-2.1M14 9.9a10 10 0 0 1 5 2.1M8.5 15.5a5 5 0 0 1 7 0M12 19.5h.01M3 3l18 18")
    val NoAccount = line("noaccount", circle(9f, 8f, 4f), "M2 21c0-4 3-6 7-6 1.6 0 3 .3 4.2.9M16.5 15.5l5 5M21.5 15.5l-5 5")
    val PhoneLock = line("phonelock", "M8 2h8a2 2 0 0 1 2 2v16a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2z", "M10 12.5h4v3.5h-4z", "M10.8 12.5v-1.2a1.2 1.2 0 0 1 2.4 0v1.2", "M11 18.5h2")
    val Shield = line("shield", "M12 3l8 3v6c0 4.5-3.4 8-8 9-4.6-1-8-4.5-8-9V6z", "M8.5 12l2.5 2.5 4.5-5")
    val Dice = line("dice", "M6 3h12a3 3 0 0 1 3 3v12a3 3 0 0 1-3 3H6a3 3 0 0 1-3-3V6a3 3 0 0 1 3-3z", "M8 8h.01M16 8h.01M12 12h.01M8 16h.01M16 16h.01")
    val Edit = line("edit", "M4 20h4L19 9l-4-4L4 16z", "M13.5 6.5l4 4")
    val Clock = line("clock", circle(12f, 12f, 9f), "M12 7v5l3 2")
    val Users = line("users", circle(9f, 8f, 3.5f), "M2.5 20c0-3.5 3-5.5 6.5-5.5s6.5 2 6.5 5.5", "M16 4.5a3.5 3.5 0 0 1 0 7M18 14.6c2 .6 3.5 2.3 3.5 5.4")
    val Image = line("image", "M5 4h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z", circle(9f, 9.5f, 1.8f), "M21 16l-5-5-9 9")
    val Pdf = line("pdf", "M7 3h7l5 5v11a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z", "M14 3v5h5", "M8.5 13h7M8.5 16.5h5")
    val TextLines = line("text", "M4 6h16M4 10h16M4 14h10M4 18h7")
    val MapPin = line("map-pin", "M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0z", circle(12f, 10f, 3f))
    val Road = line("road", "M8 21 10 3M16 21 14 3", "M12 6v2M12 11v2M12 16v2")
    val Megaphone = line("megaphone", "M3 11v2a1 1 0 0 0 1 1h2l5 4V6L6 10H4a1 1 0 0 0-1 1z", "M15 9a3 3 0 0 1 0 6M18 6.5a7 7 0 0 1 0 11")

    // The round two-arrow cycle people know as sync (v1.30), for "synced" badges and history
    val Sync = line("sync", "M20 12a8 8 0 0 0-14.3-4.9", "M4.5 4v3.6h3.6", "M4 12a8 8 0 0 0 14.3 4.9", "M19.5 20v-3.6h-3.6")
    /** Two phones with arrows passing between them: Sync between phones. */
    val SyncPhones = line(
        "sync-phones",
        "M2 7.5a1.5 1.5 0 0 1 1.5-1.5h3a1.5 1.5 0 0 1 1.5 1.5v9a1.5 1.5 0 0 1-1.5 1.5h-3A1.5 1.5 0 0 1 2 16.5z",
        "M16 7.5a1.5 1.5 0 0 1 1.5-1.5h3a1.5 1.5 0 0 1 1.5 1.5v9a1.5 1.5 0 0 1-1.5 1.5h-3a1.5 1.5 0 0 1-1.5-1.5z",
        "M10 10h4.5M12.8 8.2l1.8 1.8-1.8 1.8", "M14 14H9.5M11.2 12.2 9.4 14l1.8 1.8",
    )
    val Search = line("search", circle(11f, 11f, 7f), "M20 20l-4-4")
    val QrIcon = line("qr", "M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4z", "M14 14h2v2h-2zM18 18h2v2h-2zM14 18h2M18 14h2")
    val Moon = line("moon", "M20 14.5A8.5 8.5 0 1 1 9.5 4a7 7 0 0 0 10.5 10.5z")
    val Gift = line("gift", "M4 10h16v10H4zM3 7h18v3H3zM12 7v13", "M12 7c-1.5-3-5-3-5-1s3 1 5 1zM12 7c1.5-3 5-3 5-1s-3 1-5 1z")
    val Backup = line("backup", "M7 18a5 5 0 0 1-.5-9.97A6 6 0 0 1 18 8.5a4.5 4.5 0 0 1-.5 9.5", "M12 12v8M9 15l3-3 3 3")

    val Car = line("car", "M3 16v-3l2.2-5.2A2 2 0 0 1 7 6.5h10a2 2 0 0 1 1.8 1.3L21 13v3a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1z", "M3 13h18", circle(7.5f, 17f, 1.8f), circle(16.5f, 17f, 1.8f))
    val Bed = line("bed", "M3 19V6M3 14h18v5M21 14v-2a3 3 0 0 0-3-3h-7v5", circle(7f, 11f, 1.8f))
    val Bag = line("bag", "M5 8h14l-1.2 11.2a2 2 0 0 1-2 1.8H8.2a2 2 0 0 1-2-1.8z", "M9 8V6.5a3 3 0 0 1 6 0V8")
    val Bolt = line("bolt", "M13 2.5 5 13.5h6l-1 8 8-11h-6z")
    val BoltOff = line("boltoff", "M13 2.5 5 13.5h6l-1 8 8-11h-6z", "M3.5 3.5l17 17")
    val Archive = line("archive", "M3 4h18v4H3z", "M5 8v11a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V8", "M10 12h4")
    val ArrowRight = line("arrowright", "M5 12h14M13 6l6 6-6 6")
    val ArrowDown = line("arrowdown", "M12 5v14M19 12l-7 7-7-7")
    val ArrowUp = line("arrowup", "M12 19V5M5 12l7-7 7 7")
    /** Wallet (Lucide "wallet"), for the personal tracker. */
    val Wallet = line("wallet", "M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2a1 1 0 0 0-1-1", "M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4")
    /** Two equal people side by side, for 1:1 friend splits. */
    val Friend = line("friend", circle(7f, 8.5f, 3f), "M2 20c0-3 2.2-5.2 5-5.2s5 2.2 5 5.2", circle(17f, 8.5f, 3f), "M12 20c0-3 2.2-5.2 5-5.2s5 2.2 5 5.2")
    /** Cloud outline; drawn with [Slash] over it for "no cloud". */
    val Cloud = line("cloud", "M7 18h10a4 4 0 0 0 .6-7.95A6 6 0 0 0 6.2 9.1 4.5 4.5 0 0 0 7 18z")
    val Slash = line("slash", "M4 4l16 16")
    val Filter = line("filter", "M4 6h16M7 12h10M10 18h4")

    // Stand-alone Interactive HTML export icon
    val Globe = line("globe", circle(12f, 12f, 9f), "M12 3a15 15 0 0 0 0 18", "M12 3a15 15 0 0 1 0 18", "M3 12h18")

    // Financial budget icon (clean wallet/vault meter representation)
    val Budget = line("budget", "M19 5H5a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2z", "M16 12a2 2 0 1 1-4 0 2 2 0 0 1 4 0z", "M3 9.5h18")

    // Shapes icon for Group Type presets
    val Shapes = line("shapes", "M8.3 10a.7.7 0 0 1-.626-1.079L11.4 3a.7.7 0 0 1 1.198-.043L16.3 8.9a.7.7 0 0 1-.572 1.1Z", "M4 14h5a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-5a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1z", "M14 17.5a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0")

    // Multi-Payer expense split icon
    // One stem forking into two arrows: one bill, two shares (v1.30; was crossing arrows, read as shuffle)
    val Split = line("split", "M12 21v-7", "M12 14 6 8", "M12 14l6-6", "M6 12V8h4", "M18 12V8h-4")

    val ChevronRight = line("chevright", "M9 6l6 6-6 6")
    val ChevronLeft = line("chevleft", "M15 6l-6 6 6 6")

    // Two stacked sheets: copy to clipboard
    val Copy = line("copy", "M10 8h9a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-9a2 2 0 0 1-2-2v-9a2 2 0 0 1 2-2z", "M16 8V5a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h3")
    // Remove a person from a group
    val UserMinus = line("userminus", circle(9f, 8f, 4f), "M2 21c0-4 3-6 7-6s7 2 7 6M16 11h6")
    // Swap / exchange (currency conversion)
    val Exchange = line("exchange", "M4 8h13M14 4l4 4-4 4", "M20 16H7M10 12l-4 4 4 4")
    // Warning triangle
    val Alert = line("alert", "M12 4 2.8 19.5a1 1 0 0 0 .9 1.5h16.6a1 1 0 0 0 .9-1.5z", "M12 10v4.5", "M12 17.6v.1")
    // File (generic document)
    val Camera = line("camera", "M14.5 4h-5L7 7H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-3z", circle(12f, 13f, 3f))
    val File = line("file", "M7 3h7l5 5v11a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z", "M14 3v5h5")
    val Folder = line("folder", "M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z")
    val Key = line("key", "M14.5 9.5a4 4 0 1 0-3.6 4L9 15.4V18H6.5v2.5H4v-2.6l6.6-6.6", "M15 8h.01")
    val Pin = line("pin", "M9 4h6l-1 6 3 3H7l3-3z", "M12 13v7")

    // Receipt icon
    val Receipt = line("receipt", "M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1Z", "M8 7h8", "M8 11h8", "M8 15h5")

    /** Line icon for an expense category. */
    fun category(name: String): ImageVector = when (name) {
        "Food" -> Food
        "Travel" -> Car
        "Stay" -> Bed
        "Shopping" -> Bag
        "Fun" -> Party
        "Bills" -> Bolt
        else -> Dots
    }

    fun group(icon: String): ImageVector = when (icon) {
        "trip" -> Sun
        "home" -> Home
        "food" -> Food
        "trek" -> Mountain
        "party" -> Party
        else -> Dots
    }
}
