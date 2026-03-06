package com.example.foodmenu.ui.navigation

sealed class Screen(val route: String) {
    object FoodList : Screen("food_list")
    object FoodDetail : Screen("food_detail/{foodId}") {
        fun createRoute(foodId: String) = "food_detail/$foodId"
    }
    object AddFood : Screen("add_food") {
        fun route() = "add_food"
    }
}
