package com.example.foodmenu.model

import com.google.gson.annotations.SerializedName

// Response wrapper from API
data class MealResponse(
    @SerializedName("meals")
    val meals: List<Food>?
)

// Food model class
data class Food(
    @SerializedName("idMeal")
    val id: String,
    
    @SerializedName("strMeal")
    val name: String,
    
    @SerializedName("strCategory")
    val category: String?,
    
    @SerializedName("strArea")
    val area: String?,
    
    @SerializedName("strMealThumb")
    val image: String?,
    
    @SerializedName("strTags")
    val tags: String?,
    
    @SerializedName("strInstructions")
    val instructions: String?
)
