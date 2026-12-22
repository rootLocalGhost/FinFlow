package com.rootlocalghost.finflow.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIconMapper {

    val availableIconKeys: List<Pair<String, ImageVector>> = listOf(
        "restaurant" to Icons.Rounded.Restaurant,
        "coffee" to Icons.Rounded.Coffee,
        "shopping_basket" to Icons.Rounded.ShoppingBasket,
        "directions_car" to Icons.Rounded.DirectionsCar,
        "home" to Icons.Rounded.Home,
        "bolt" to Icons.Rounded.Bolt,
        "shopping_bag" to Icons.Rounded.ShoppingBag,
        "medical_services" to Icons.Rounded.MedicalServices,
        "movie" to Icons.Rounded.Movie,
        "school" to Icons.Rounded.School,
        "fitness_center" to Icons.Rounded.FitnessCenter,
        "pets" to Icons.Rounded.Pets,
        "subscriptions" to Icons.Rounded.Subscriptions,
        "work" to Icons.Rounded.Work,
        "laptop" to Icons.Rounded.Laptop,
        "storefront" to Icons.Rounded.Storefront,
        "trending_up" to Icons.AutoMirrored.Rounded.TrendingUp,
        "card_giftcard" to Icons.Rounded.CardGiftcard,
        "shield" to Icons.Rounded.Shield,
        "flight" to Icons.Rounded.Flight,
        "account_balance" to Icons.Rounded.AccountBalance,
        "savings" to Icons.Rounded.Savings,
        "umbrella" to Icons.Rounded.Umbrella,
        "category" to Icons.Rounded.Category
    )

    val customCategoryColors: List<Long> = listOf(
        0xFFE06D53,
        0xFF0E8A5F,
        0xFF0B5D8E,
        0xFFD99B26,
        0xFF8E5EC7,
        0xFFC75B7A,
        0xFF2FA4A9,
        0xFF4D6CFA
    )

    private val iconMap = availableIconKeys.toMap()

    fun iconFor(key: String): ImageVector = iconMap[key] ?: Icons.Rounded.Category
}
