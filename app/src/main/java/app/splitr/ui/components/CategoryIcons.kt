package app.splitr.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/*
 * Category icons from Lucide (https://lucide.dev), drawn at Splitr's 1.8 stroke with round caps and joins.
 *
 * ISC License
 * Copyright (c) for portions of Lucide are held by Cole Bemis 2013-2022 as part of Feather (MIT).
 * All other copyright (c) for Lucide are held by Lucide Contributors 2022.
 * Permission to use, copy, modify, and/or distribute this software for any purpose with or without fee is
 * hereby granted, provided that the above copyright notice and this permission notice appear in all copies.
 * THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHOR DISCLAIMS ALL WARRANTIES WITH REGARD TO THIS SOFTWARE.
 */

internal fun lucide(name: String, vararg paths: String): ImageVector {
    val b = ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    for (d in paths) {
        b.addPath(
            pathData = addPathNodes(d), fill = null, stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
        )
    }
    return b.build()
}

/** One icon per category and subcategory id, as mapped in the category list (lucideIcon). */
object CategoryIcons {
    /** lucide: utensils */
    val FoodDrink = lucide(
        "utensils",
        "M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2",
        "M7 2v20",
        "M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3Zm0 0v7",
    )
    /** lucide: shopping-cart */
    val Groceries = lucide(
        "shopping-cart",
        "M7 21a1 1 0 1 0 2 0a1 1 0 1 0 -2 0",
        "M18 21a1 1 0 1 0 2 0a1 1 0 1 0 -2 0",
        "M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12",
    )
    /** lucide: utensils-crossed */
    val DiningOut = lucide(
        "utensils-crossed",
        "m16 2-2.3 2.3a3 3 0 0 0 0 4.2l1.8 1.8a3 3 0 0 0 4.2 0L22 8",
        "M15 15 3.3 3.3a4.2 4.2 0 0 0 0 6l7.3 7.3c.7.7 2 .7 2.8 0L15 15Zm0 0 7 7",
        "m2.1 21.8 6.4-6.3",
        "m19 5-7 7",
    )
    /** lucide: bike */
    val FoodDelivery = lucide(
        "bike",
        "M15 17.5a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0",
        "M2 17.5a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0",
        "M14 5a1 1 0 1 0 2 0a1 1 0 1 0 -2 0",
        "M12 17.5V14l-3-3 4-3 2 3h2",
    )
    /** lucide: coffee */
    val CoffeeBakery = lucide(
        "coffee",
        "M10 2v2",
        "M14 2v2",
        "M16 8a1 1 0 0 1 1 1v8a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4V9a1 1 0 0 1 1-1h14a4 4 0 1 1 0 8h-1",
        "M6 2v2",
    )
    /** lucide: beer */
    val DrinksNightlife = lucide(
        "beer",
        "M17 11h1a3 3 0 0 1 0 6h-1",
        "M9 12v6",
        "M13 12v6",
        "M14 7.5c-1 0-1.44.5-3 .5s-2-.5-3-.5-1.72.5-2.5.5a2.5 2.5 0 0 1 0-5c.78 0 1.57.5 2.5.5S9.44 2 11 2s2 1.5 3 1.5 1.72-.5 2.5-.5a2.5 2.5 0 0 1 0 5c-.78 0-1.5-.5-2.5-.5Z",
        "M5 8v12a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2V8",
    )
    /** lucide: popcorn */
    val Snacks = lucide(
        "popcorn",
        "M18 8a2 2 0 0 0 0-4 2 2 0 0 0-4 0 2 2 0 0 0-4 0 2 2 0 0 0-4 0 2 2 0 0 0 0 4",
        "M10 22 9 8",
        "m14 22 1-14",
        "M20 8c.5 0 .9.4.8 1l-2.6 12c-.1.5-.7 1-1.2 1H7c-.6 0-1.1-.4-1.2-1L3.2 9c-.1-.6.3-1 .8-1Z",
    )
    /** lucide: house */
    val HousingUtilities = lucide(
        "house",
        "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8",
        "M3 10a2 2 0 0 1 .709-1.528l7-5.999a2 2 0 0 1 2.582 0l7 5.999A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z",
    )
    /** lucide: key-round */
    val Rent = lucide(
        "key-round",
        "M2.586 17.414A2 2 0 0 0 2 18.828V21a1 1 0 0 0 1 1h3a1 1 0 0 0 1-1v-1a1 1 0 0 1 1-1h1a1 1 0 0 0 1-1v-1a1 1 0 0 1 1-1h.172a2 2 0 0 0 1.414-.586l.814-.814a6.5 6.5 0 1 0-4-4z",
        "M16 7.5a0.5 0.5 0 1 0 1 0a0.5 0.5 0 1 0 -1 0",
    )
    /** lucide: zap */
    val Electricity = lucide(
        "zap",
        "M4 14a1 1 0 0 1-.78-1.63l9.9-10.2a.5.5 0 0 1 .86.46l-1.92 6.02A1 1 0 0 0 13 10h7a1 1 0 0 1 .78 1.63l-9.9 10.2a.5.5 0 0 1-.86-.46l1.92-6.02A1 1 0 0 0 11 14z",
    )
    /** lucide: droplet */
    val Water = lucide(
        "droplet",
        "M12 22a7 7 0 0 0 7-7c0-2-1-3.9-3-5.5s-3.5-4-4-6.5c-.5 2.5-2 4.9-4 6.5C6 11.1 5 13 5 15a7 7 0 0 0 7 7z",
    )
    /** lucide: flame */
    val CookingGas = lucide(
        "flame",
        "M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.153.433-2.294 1-3a2.5 2.5 0 0 0 2.5 2.5z",
    )
    /** lucide: wifi */
    val WifiBroadband = lucide(
        "wifi",
        "M12 20h.01",
        "M2 8.82a15 15 0 0 1 20 0",
        "M5 12.859a10 10 0 0 1 14 0",
        "M8.5 16.429a5 5 0 0 1 7 0",
    )
    /** lucide: building-2 */
    val Maintenance = lucide(
        "building-2",
        "M6 22V4a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v18Z",
        "M6 12H4a2 2 0 0 0-2 2v6a2 2 0 0 0 2 2h2",
        "M18 9h2a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-2",
        "M10 6h4",
        "M10 10h4",
        "M10 14h4",
        "M10 18h4",
    )
    /** lucide: sparkles */
    val MaidHelp = lucide(
        "sparkles",
        "M9.937 15.5A2 2 0 0 0 8.5 14.063l-6.135-1.582a.5.5 0 0 1 0-.962L8.5 9.936A2 2 0 0 0 9.937 8.5l1.582-6.135a.5.5 0 0 1 .963 0L14.063 8.5A2 2 0 0 0 15.5 9.937l6.135 1.581a.5.5 0 0 1 0 .964L15.5 14.063a2 2 0 0 0-1.437 1.437l-1.582 6.135a.5.5 0 0 1-.963 0z",
        "M20 3v4",
        "M22 5h-4",
        "M4 17v2",
        "M5 18H3",
    )
    /** lucide: spray-can */
    val HouseholdSupplies = lucide(
        "spray-can",
        "M3 3h.01",
        "M7 5h.01",
        "M11 7h.01",
        "M3 7h.01",
        "M7 9h.01",
        "M3 11h.01",
        "M15 5h4v4h-4z",
        "m19 9 2 2v10c0 .6-.4 1-1 1h-6c-.6 0-1-.4-1-1V11l2-2",
        "m13 14 8-2",
        "m13 19 8-2",
    )
    /** lucide: sofa */
    val FurnitureAppliances = lucide(
        "sofa",
        "M20 9V6a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v3",
        "M2 16a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-5a2 2 0 0 0-4 0v1.5a.5.5 0 0 1-.5.5h-11a.5.5 0 0 1-.5-.5V11a2 2 0 0 0-4 0z",
        "M4 18v2",
        "M20 18v2",
        "M12 4v9",
    )
    /** lucide: car */
    val TravelTransport = lucide(
        "car",
        "M19 17h2c.6 0 1-.4 1-1v-3c0-.9-.7-1.7-1.5-1.9C18.7 10.6 16 10 16 10s-1.3-1.4-2.2-2.3c-.5-.4-1.1-.7-1.8-.7H5c-.6 0-1.1.4-1.4.9l-1.4 2.9A3.7 3.7 0 0 0 2 12v4c0 .6.4 1 1 1h2",
        "M5 17a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
        "M9 17h6",
        "M15 17a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
    )
    /** lucide: car-taxi-front */
    val CabsRideshare = lucide(
        "car-taxi-front",
        "M10 2h4",
        "m21 8-2 2-1.5-3.7A2 2 0 0 0 15.646 5H8.4a2 2 0 0 0-1.903 1.257L5 10 3 8",
        "M7 14h.01",
        "M17 14h.01",
        "M5 10h14a2 2 0 0 1 2 2v4a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-4a2 2 0 0 1 2 -2z",
        "M5 18v2",
        "M19 18v2",
    )
    /** lucide: bus */
    val AutoPublicTransit = lucide(
        "bus",
        "M8 6v6",
        "M15 6v6",
        "M2 12h19.6",
        "M18 18h3s.5-1.7.8-2.8c.1-.4.2-.8.2-1.2 0-.4-.1-.8-.2-1.2l-1.4-5C20.1 6.8 19.1 6 18 6H4a2 2 0 0 0-2 2v10h3",
        "M5 18a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
        "M9 18h5",
        "M14 18a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
    )
    /** lucide: fuel */
    val Fuel = lucide(
        "fuel",
        "M3 22L15 22",
        "M4 9L14 9",
        "M14 22V4a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v18",
        "M14 13h2a2 2 0 0 1 2 2v2a2 2 0 0 0 2 2a2 2 0 0 0 2-2V9.83a2 2 0 0 0-.59-1.42L18 5",
    )
    /** lucide: circle-parking */
    val ParkingTolls = lucide(
        "circle-parking",
        "M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0",
        "M9 17V7h4a3 3 0 0 1 0 6H9",
    )
    /** lucide: plane */
    val Flights = lucide(
        "plane",
        "M17.8 19.2 16 11l3.5-3.5C21 6 21.5 4 21 3c-1-.5-3 0-4.5 1.5L13 8 4.8 6.2c-.5-.1-.9.1-1.1.5l-.3.5c-.2.5-.1 1 .3 1.3L9 12l-2 3H4l-1 1 3 2 2 3 1-1v-3l3-2 3.5 5.3c.3.4.8.5 1.3.3l.5-.2c.4-.3.6-.7.5-1.2z",
    )
    /** lucide: train-front */
    val TrainsBuses = lucide(
        "train-front",
        "M8 3.1V7a4 4 0 0 0 8 0V3.1",
        "m9 15-1-1",
        "m15 15 1-1",
        "M9 19c-2.8 0-5-2.2-5-5v-4a8 8 0 0 1 16 0v4c0 2.8-2.2 5-5 5Z",
        "m8 19-2 3",
        "m16 19 2 3",
    )
    /** lucide: bed-double */
    val HotelsStays = lucide(
        "bed-double",
        "M2 20v-8a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v8",
        "M4 10V6a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v4",
        "M12 4v6",
        "M2 18h20",
    )
    /** lucide: key-square */
    val VehicleRental = lucide(
        "key-square",
        "M12.4 2.7a2.5 2.5 0 0 1 3.4 0l5.5 5.5a2.5 2.5 0 0 1 0 3.4l-3.7 3.7a2.5 2.5 0 0 1-3.4 0L8.7 9.8a2.5 2.5 0 0 1 0-3.4z",
        "m14 7 3 3",
        "m9.4 10.6-6.814 6.814A2 2 0 0 0 2 18.828V21a1 1 0 0 0 1 1h3a1 1 0 0 0 1-1v-1a1 1 0 0 1 1-1h1a1 1 0 0 0 1-1v-1a1 1 0 0 1 1-1h.172a2 2 0 0 0 1.414-.586l.814-.814",
    )
    /** lucide: party-popper */
    val EntertainmentSocial = lucide(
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
    /** lucide: clapperboard */
    val MoviesShows = lucide(
        "clapperboard",
        "M20.2 6 3 11l-.9-2.4c-.3-1.1.3-2.2 1.3-2.5l13.5-4c1.1-.3 2.2.3 2.5 1.3Z",
        "m6.2 5.3 3.1 3.9",
        "m12.4 3.4 3.1 4",
        "M3 11h18v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2Z",
    )
    /** lucide: ticket */
    val EventsConcerts = lucide(
        "ticket",
        "M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z",
        "M13 5v2",
        "M13 17v2",
        "M13 11v2",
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
    /** lucide: gamepad-2 */
    val GamesBowling = lucide(
        "gamepad-2",
        "M6 11L10 11",
        "M8 9L8 13",
        "M15 12L15.01 12",
        "M18 10L18.01 10",
        "M17.32 5H6.68a4 4 0 0 0-3.978 3.59c-.006.052-.01.101-.017.152C2.604 9.416 2 14.456 2 16a3 3 0 0 0 3 3c1 0 1.5-.5 2-1l1.414-1.414A2 2 0 0 1 9.828 16h4.344a2 2 0 0 1 1.414.586L17 18c.5.5 1 1 2 1a3 3 0 0 0 3-3c0-1.545-.604-6.584-.685-7.258-.007-.05-.011-.1-.017-.151A4 4 0 0 0 17.32 5z",
    )
    /** lucide: compass */
    val ActivitiesTours = lucide(
        "compass",
        "m16.24 7.76-1.804 5.411a2 2 0 0 1-1.265 1.265L7.76 16.24l1.804-5.411a2 2 0 0 1 1.265-1.265z",
        "M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0",
    )
    /** lucide: cake */
    val PartySupplies = lucide(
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
    /** lucide: tv */
    val SubscriptionsServices = lucide(
        "tv",
        "M4 7h16a2 2 0 0 1 2 2v11a2 2 0 0 1 -2 2h-16a2 2 0 0 1 -2 -2v-11a2 2 0 0 1 2 -2z",
        "M17 2L12 7L7 2",
    )
    val Streaming get() = SubscriptionsServices
    /** lucide: headphones */
    val MusicApps = lucide(
        "headphones",
        "M3 14h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-7a9 9 0 0 1 18 0v7a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3",
    )
    /** lucide: shirt */
    val Laundry = lucide(
        "shirt",
        "M20.38 3.46 16 2a4 4 0 0 1-8 0L3.62 3.46a2 2 0 0 0-1.34 2.23l.58 3.47a1 1 0 0 0 .99.84H6v10c0 1.1.9 2 2 2h8a2 2 0 0 0 2-2V10h2.15a1 1 0 0 0 .99-.84l.58-3.47a2 2 0 0 0-1.34-2.23z",
    )
    /** lucide: wrench */
    val Repairs = lucide(
        "wrench",
        "M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z",
    )
    /** lucide: shapes */
    val GeneralOther = lucide(
        "shapes",
        "M8.3 10a.7.7 0 0 1-.626-1.079L11.4 3a.7.7 0 0 1 1.198-.043L16.3 8.9a.7.7 0 0 1-.572 1.1Z",
        "M4 14h5a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-5a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1z",
        "M14 17.5a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0",
    )
    /** lucide: gift */
    val Gifts = lucide(
        "gift",
        "M4 8h16a1 1 0 0 1 1 1v2a1 1 0 0 1 -1 1h-16a1 1 0 0 1 -1 -1v-2a1 1 0 0 1 1 -1z",
        "M12 8v13",
        "M19 12v7a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2v-7",
        "M7.5 8a2.5 2.5 0 0 1 0-5A4.8 8 0 0 1 12 8a4.8 8 0 0 1 4.5-5 2.5 2.5 0 0 1 0 5",
    )
    /** lucide: pill */
    val Medical = lucide(
        "pill",
        "m10.5 20.5 10-10a4.95 4.95 0 1 0-7-7l-10 10a4.95 4.95 0 1 0 7 7Z",
        "m8.5 8.5 7 7",
    )
    /** lucide: paw-print */
    val PetCare = lucide(
        "paw-print",
        "M9 4a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
        "M16 8a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
        "M18 16a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
        "M9 10a5 5 0 0 1 5 5v3.5a3.5 3.5 0 0 1-6.84 1.045Q6.52 17.48 4.46 16.84A3.5 3.5 0 0 1 5.5 10Z",
    )
    /** lucide: receipt-indian-rupee */
    val TaxesFees = lucide(
        "receipt-indian-rupee",
        "M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1Z",
        "M8 7h8",
        "M12 17.5 8 15h1a4 4 0 0 0 0-8",
        "M8 11h8",
    )
    /** lucide: hand-coins */
    val SettleUp = lucide(
        "hand-coins",
        "M11 15h2a2 2 0 1 0 0-4h-3c-.6 0-1.1.2-1.4.6L3 17",
        "m7 21 1.6-1.4c.3-.4.8-.6 1.4-.6h4c1.1 0 2.1-.4 2.8-1.2l4.6-4.4a2 2 0 0 0-2.75-2.91l-4.2 3.9",
        "m2 16 6 6",
        "M13.1 9a2.9 2.9 0 1 0 5.8 0a2.9 2.9 0 1 0 -5.8 0",
        "M3 5a3 3 0 1 0 6 0a3 3 0 1 0 -6 0",
    )
    /** lucide: tag */
    val Uncategorized = lucide(
        "tag",
        "M12.586 2.586A2 2 0 0 0 11.172 2H4a2 2 0 0 0-2 2v7.172a2 2 0 0 0 .586 1.414l8.704 8.704a2.426 2.426 0 0 0 3.42 0l6.58-6.58a2.426 2.426 0 0 0 0-3.42z",
        "M7 7.5a0.5 0.5 0 1 0 1 0a0.5 0.5 0 1 0 -1 0",
    )

    /** lucide: car-front */
    val VehicleService = lucide(
        "car-front",
        "m21 8-2 2-1.5-3.7A2 2 0 0 0 15.646 5H8.4a2 2 0 0 0-1.903 1.257L5 10 3 8",
        "M7 14h.01",
        "M17 14h.01",
        "M5 10h14a2 2 0 0 1 2 2v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4a2 2 0 0 1 2-2z",
        "M5 18v2",
        "M19 18v2",
    )

    /** lucide: flower-2 (an offering) */
    val TemplesOfferings = lucide(
        "flower-2",
        "M12 5a3 3 0 1 1 3 3m-3-3a3 3 0 1 0-3 3m3-3v1M9 8a3 3 0 1 0 3 3M9 8h1m5 0a3 3 0 1 1-3 3m3-3h-1m-2 3v-1",
        "M14 8a2 2 0 1 1-4 0a2 2 0 1 1 4 0",
        "M12 10v12",
        "M12 22c4.2 0 7-1.667 7-5-4.2 0-7 1.667-7 5Z",
        "M12 22c-4.2 0-7-1.667-7-5 4.2 0 7 1.667 7 5Z",
    )

    private val byId: Map<String, ImageVector> by lazy {
        mapOf(
            "food_drink" to FoodDrink,
            "groceries" to Groceries,
            "dining_out" to DiningOut,
            "food_delivery" to FoodDelivery,
            "coffee_bakery" to CoffeeBakery,
            "drinks_nightlife" to DrinksNightlife,
            "snacks" to Snacks,
            "housing_utilities" to HousingUtilities,
            "rent" to Rent,
            "electricity" to Electricity,
            "water" to Water,
            "cooking_gas" to CookingGas,
            "wifi_broadband" to WifiBroadband,
            "maintenance" to Maintenance,
            "maid_help" to MaidHelp,
            "household_supplies" to HouseholdSupplies,
            "furniture_appliances" to FurnitureAppliances,
            "travel_transport" to TravelTransport,
            "cabs_rideshare" to CabsRideshare,
            "auto_public_transit" to AutoPublicTransit,
            "fuel" to Fuel,
            "parking_tolls" to ParkingTolls,
            "flights" to Flights,
            "trains_buses" to TrainsBuses,
            "hotels_stays" to HotelsStays,
            "vehicle_rental" to VehicleRental,
            "vehicle_service" to VehicleService,
            "entertainment_social" to EntertainmentSocial,
            "movies_shows" to MoviesShows,
            "events_concerts" to EventsConcerts,
            "sports_turf" to SportsTurf,
            "games_bowling" to GamesBowling,
            "activities_tours" to ActivitiesTours,
            "party_supplies" to PartySupplies,
            "subscriptions_services" to SubscriptionsServices,
            "streaming" to Streaming,
            "music_apps" to MusicApps,
            "laundry" to Laundry,
            "repairs" to Repairs,
            "general_other" to GeneralOther,
            "temples_offerings" to TemplesOfferings,
            "gifts" to Gifts,
            "medical" to Medical,
            "pet_care" to PetCare,
            "taxes_fees" to TaxesFees,
            "settle_up" to SettleUp,
            "uncategorized" to Uncategorized,
        )
    }

    /** Icon for a category or subcategory id; the tag icon when unknown. */
    fun of(id: String): ImageVector = byId[id] ?: Uncategorized
}
