package app.splitr.ui.components

import androidx.compose.ui.graphics.vector.ImageVector

/** Group avatar icons, one per preset (Lucide, ISC licence; see CategoryIcons.kt). */
object GroupPresetIcons {
    /** lucide: house */
    val Flatmates = lucide(
        "house",
        "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8",
        "M3 10a2 2 0 0 1 .709-1.528l7-5.999a2 2 0 0 1 2.582 0l7 5.999A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z",
    )
    /** lucide: heart */
    val Couple = lucide(
        "heart",
        "M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z",
    )
    /** lucide: house-plus */
    val Family = lucide(
        "house-plus",
        "M13.22 2.416a2 2 0 0 0-2.511.057l-7 5.999A2 2 0 0 0 3 10v9a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7.354",
        "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8",
        "M15 6h6",
        "M18 3v6",
    )
    /** lucide: bed-single */
    val PgHostel = lucide(
        "bed-single",
        "M3 20v-8a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v8",
        "M5 10V6a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v4",
        "M3 18h18",
    )
    /** lucide: tree-palm */
    val BeachTrip = lucide(
        "tree-palm",
        "M13 8c0-2.76-2.46-5-5.5-5S2 5.24 2 8h2l1-1 1 1h4",
        "M13 7.14A5.82 5.82 0 0 1 16.5 6c3.04 0 5.5 2.24 5.5 5h-3l-1-1-1 1h-3",
        "M5.89 9.71c-2.15 2.15-2.3 5.47-.35 7.43l4.24-4.25.7-.7.71-.71 2.12-2.12c-1.95-1.96-5.27-1.8-7.42.35",
        "M11 15.5c.5 2.5-.17 4.5-1 6.5h4c2-5.5-.5-12-1-14",
    )
    /** lucide: car-front */
    val RoadTrip = lucide(
        "car-front",
        "m21 8-2 2-1.5-3.7A2 2 0 0 0 15.646 5H8.4a2 2 0 0 0-1.903 1.257L5 10 3 8",
        "M7 14h.01",
        "M17 14h.01",
        "M5 10h14a2 2 0 0 1 2 2v4a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-4a2 2 0 0 1 2 -2z",
        "M5 18v2",
        "M19 18v2",
    )
    /** lucide: mountain-snow */
    val MountainsTrek = lucide(
        "mountain-snow",
        "m8 3 4 8 5-5 5 15H2L8 3z",
        "M4.14 15.08c2.62-1.57 5.24-1.43 7.86.42 2.74 1.94 5.49 2 8.23.19",
    )
    /** lucide: plane */
    val FlightTrip = lucide(
        "plane",
        "M17.8 19.2 16 11l3.5-3.5C21 6 21.5 4 21 3c-1-.5-3 0-4.5 1.5L13 8 4.8 6.2c-.5-.1-.9.1-1.1.5l-.3.5c-.2.5-.1 1 .3 1.3L9 12l-2 3H4l-1 1 3 2 2 3 1-1v-3l3-2 3.5 5.3c.3.4.8.5 1.3.3l.5-.2c.4-.3.6-.7.5-1.2z",
    )
    /** lucide: tent-tree */
    val Camping = lucide(
        "tent-tree",
        "M2 4a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
        "m14 5 3-3 3 3",
        "m14 10 3-3 3 3",
        "M17 14V2",
        "M17 14H7l-5 8h20Z",
        "M8 14v8",
        "m9 14 5 8",
    )
    /** lucide: hotel */
    val Staycation = lucide(
        "hotel",
        "M10 22v-6.57",
        "M12 11h.01",
        "M12 7h.01",
        "M14 15.43V22",
        "M15 16a5 5 0 0 0-6 0",
        "M16 11h.01",
        "M16 7h.01",
        "M8 11h.01",
        "M8 7h.01",
        "M6 2h12a2 2 0 0 1 2 2v16a2 2 0 0 1 -2 2h-12a2 2 0 0 1 -2 -2v-16a2 2 0 0 1 2 -2z",
    )
    /** lucide: beer */
    val WeekendParty = lucide(
        "beer",
        "M17 11h1a3 3 0 0 1 0 6h-1",
        "M9 12v6",
        "M13 12v6",
        "M14 7.5c-1 0-1.44.5-3 .5s-2-.5-3-.5-1.72.5-2.5.5a2.5 2.5 0 0 1 0-5c.78 0 1.57.5 2.5.5S9.44 2 11 2s2 1.5 3 1.5 1.72-.5 2.5-.5a2.5 2.5 0 0 1 0 5c-.78 0-1.5-.5-2.5-.5Z",
        "M5 8v12a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2V8",
    )
    /** lucide: pizza */
    val FoodieGang = lucide(
        "pizza",
        "m12 14-1 1",
        "m13.75 18.25-1.25 1.42",
        "M17.775 5.654a15.68 15.68 0 0 0-12.121 12.12",
        "M18.8 9.3a1 1 0 0 0 2.1 7.7",
        "M21.964 20.732a1 1 0 0 1-1.232 1.232l-18-5a1 1 0 0 1-.695-1.232A19.68 19.68 0 0 1 15.732 2.037a1 1 0 0 1 1.232.695z",
    )
    /** lucide: coffee */
    val CoffeeChai = lucide(
        "coffee",
        "M10 2v2",
        "M14 2v2",
        "M16 8a1 1 0 0 1 1 1v8a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4V9a1 1 0 0 1 1-1h14a4 4 0 1 1 0 8h-1",
        "M6 2v2",
    )
    /** lucide: party-popper */
    val HouseParty = lucide(
        "party-popper",
        "M5.8 11.3 2 22l10.7-3.79",
        "M4 3h.01",
        "M22 8h.01",
        "M15 2h.01",
        "M22 20h.01",
        "m22 2-2.24.75a2.9 2.9 0 0 0-1.96 3.12c.1.86-.57 1.63-1.45 1.63h-.38c-.86 0-1.6.6-1.76 1.44L14 10",
        "m22 13-.82-.33c-.86-.34-1.82.2-1.98 1.11c-.11.7-.72 1.22-1.43 1.22H17",
        "m11 2 .33.82c.34.86-.2 1.82-1.11 1.98C9.52 4.9 9 5.52 9 6.23V7",
        "M11 13c1.93 1.93 2.83 4.17 2 5-.83.83-3.07-.07-5-2-1.93-1.93-2.83-4.17-2-5 .83-.83 3.07.07 5 2Z",
    )
    /** lucide: briefcase */
    val OfficeTeam = lucide(
        "briefcase",
        "M16 20V4a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16",
        "M4 6h16a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2h-16a2 2 0 0 1 -2 -2v-10a2 2 0 0 1 2 -2z",
    )
    /** lucide: trophy */
    val SportsTurf = lucide(
        "trophy",
        "M6 9H4.5a2.5 2.5 0 0 1 0-5H6",
        "M18 9h1.5a2.5 2.5 0 0 0 0-5H18",
        "M4 22h16",
        "M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22",
        "M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22",
        "M18 2H6v7a6 6 0 0 0 12 0V2Z",
    )
    /** lucide: cake */
    val BirthdayGift = lucide(
        "cake",
        "M20 21v-8a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v8",
        "M4 16s.5-1 2-1 2.5 2 4 2 2.5-2 4-2 2.5 2 4 2 2-1 2-1",
        "M2 21h20",
        "M7 8v3",
        "M12 8v3",
        "M17 8v3",
        "M7 4h.01",
        "M12 4h.01",
        "M17 4h.01",
    )
    /** lucide: wine */
    val WeddingEvent = lucide(
        "wine",
        "M8 22h8",
        "M7 10h10",
        "M12 15v7",
        "M12 15a5 5 0 0 0 5-5c0-2-.5-4-2-8H9c-1.5 4-2 6-2 8a5 5 0 0 0 5 5Z",
    )
    /** lucide: ticket */
    val ConcertFestival = lucide(
        "ticket",
        "M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z",
        "M13 5v2",
        "M13 17v2",
        "M13 11v2",
    )
    /** lucide: tv */
    val SharedSubs = lucide(
        "tv",
        "M4 7h16a2 2 0 0 1 2 2v11a2 2 0 0 1 -2 2h-16a2 2 0 0 1 -2 -2v-11a2 2 0 0 1 2 -2z",
        "M17 2L12 7L7 2",
    )

    private val byId: Map<String, ImageVector> by lazy {
        mapOf(
            "flatmates" to Flatmates,
            "couple" to Couple,
            "family" to Family,
            "pg_hostel" to PgHostel,
            "beach_trip" to BeachTrip,
            "road_trip" to RoadTrip,
            "mountains_trek" to MountainsTrek,
            "flight_trip" to FlightTrip,
            "camping" to Camping,
            "staycation" to Staycation,
            "weekend_party" to WeekendParty,
            "foodie_gang" to FoodieGang,
            "coffee_chai" to CoffeeChai,
            "house_party" to HouseParty,
            "office_team" to OfficeTeam,
            "sports_turf" to SportsTurf,
            "birthday_gift" to BirthdayGift,
            "wedding_event" to WeddingEvent,
            "concert_festival" to ConcertFestival,
            "shared_subs" to SharedSubs,
        )
    }

    fun of(id: String): ImageVector = byId[id] ?: Flatmates
}
