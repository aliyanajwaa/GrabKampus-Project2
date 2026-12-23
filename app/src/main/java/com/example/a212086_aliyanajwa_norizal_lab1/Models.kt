package com.example.a212086_aliyanajwa_norizal_project1

import java.util.Locale

data class RideRequest(
    val serviceType: String = "Rides",
    val passengerName: String = "",
    val pickup: String = "",
    val destination: String = ""
)

data class MenuItem(
    val id: Int,
    val name: String,
    val price: Double,
    val emoji: String
)

data class Restaurant(
    val id: Int,
    val name: String,
    val rating: String,
    val distance: String,
    val imageRes: Int,
    val menu: List<MenuItem>
)

data class Cart(
    val restaurantId: Int = -1,
    val quantities: Map<Int, Int> = emptyMap()
) {
    val itemCount: Int get() = quantities.values.sum()

    fun totalPrice(restaurant: Restaurant?): Double =
        restaurant?.menu?.sumOf { (quantities[it.id] ?: 0) * it.price } ?: 0.0
}

data class UserProfile(
    val name: String = "Aliya Najwa",
    val matric: String = "A212086",
    val phone: String = "011-51103531",
    val email: String = "a212086@siswa.ukm.edu.my",
    val college: String = "Kolej Burhanuddin Helmi",
    val walletBalance: Double = 50.0,
    val ordersPlaced: Int = 0
)

data class ActivityItem(
    val id: Int,
    val category: String,
    val title: String,
    val subtitle: String,
    val amount: String
)

val restaurants = listOf(
    Restaurant(
        id = 1,
        name = "Kafe Siswa UKM - Tomyam & Seafood",
        rating = "4.4",
        distance = "1.3km",
        imageRes = R.drawable.kafe_siswa,
        menu = listOf(
            MenuItem(101, "Tomyam Campur", 8.50, "🍲"),
            MenuItem(102, "Nasi Goreng Kampung", 7.00, "🍛"),
            MenuItem(103, "Teh Ais Kaw", 2.50, "🧋")
        )
    ),
    Restaurant(
        id = 2,
        name = "Burger Bangi - Gateway UKM",
        rating = "4.4",
        distance = "1.3km",
        imageRes = R.drawable.burger_bangi,
        menu = listOf(
            MenuItem(201, "Burger Daging Special", 6.50, "🍔"),
            MenuItem(202, "Burger Ayam Double", 7.50, "🍔"),
            MenuItem(203, "Cheesy Fries", 5.00, "🍟")
        )
    ),
    Restaurant(
        id = 3,
        name = "Warung Nasi Kampus - Bangi",
        rating = "4.6",
        distance = "0.8km",
        imageRes = R.drawable.warung_nasi,
        menu = listOf(
            MenuItem(301, "Nasi Ayam Geprek", 8.00, "🍗"),
            MenuItem(302, "Nasi Lemak Ayam", 6.50, "🍛"),
            MenuItem(303, "Sirap Bandung", 2.50, "🥤")
        )
    ),
    Restaurant(
        id = 4,
        name = "Kedai Burger Pelajar",
        rating = "4.3",
        distance = "1.1km",
        imageRes = R.drawable.burger_pelajar,
        menu = listOf(
            MenuItem(401, "Burger Ayam Crispy", 6.00, "🍔"),
            MenuItem(402, "Oblong Daging", 7.50, "🌭"),
            MenuItem(403, "Milo Ais", 3.00, "🥤")
        )
    )
)

fun findRestaurant(id: Int): Restaurant? = restaurants.find { it.id == id }

fun formatRM(amount: Double): String = String.format(Locale.US, "RM%.2f", amount)