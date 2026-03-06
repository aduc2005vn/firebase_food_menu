package com.example.foodmenu.ui.state

import com.example.foodmenu.model.Food

sealed class FoodUiState {
    object Loading : FoodUiState()
    data class Success(val foods: List<Food>) : FoodUiState()
    data class Error(val message: String) : FoodUiState()
}
