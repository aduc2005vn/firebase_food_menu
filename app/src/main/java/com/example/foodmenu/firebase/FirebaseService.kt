package com.example.foodmenu.firebase

import com.example.foodmenu.model.Food
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

object FirebaseService {
    private val database = FirebaseDatabase.getInstance()
    private val foodsRef = database.getReference("foods")

    fun getFoodsFlow(): Flow<List<Food>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val foods = mutableListOf<Food>()
                for (childSnapshot in snapshot.children) {
                    try {
                        val foodMap = childSnapshot.value as? Map<String, Any>
                        if (foodMap != null) {
                            val food = Food(
                                id = foodMap["id"] as? String ?: childSnapshot.key ?: "",
                                name = foodMap["name"] as? String ?: "",
                                category = foodMap["category"] as? String,
                                area = foodMap["area"] as? String,
                                image = foodMap["image"] as? String,
                                tags = foodMap["tags"] as? String,
                                instructions = foodMap["instructions"] as? String
                            )
                            foods.add(food)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                trySend(foods).isSuccess
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        }

        foodsRef.addValueEventListener(listener)
        awaitClose { foodsRef.removeEventListener(listener) }
    }

    suspend fun updateFood(foodId: String, food: Food) {
        foodsRef.child(foodId).setValue(food)
    }

    suspend fun addFood(food: Food) {
        foodsRef.child(food.id).setValue(food)
    }

    suspend fun deleteFood(foodId: String) {
        foodsRef.child(foodId).removeValue()
    }

    // Initialize with sample data (for first use)
    fun initializeSampleData() {
        foodsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    // Only add sample data if database is empty
                    val sampleFoods = listOf(
                        Food(
                            id = "1",
                            name = "Cơm Tấm Sài Gòn",
                            category = "Main Course",
                            area = "Vietnam",
                            image = "https://via.placeholder.com/300?text=Com+Tam",
                            tags = "rice, vietnamese",
                            instructions = "Cơm tấm là một món ăn truyền thống của Sài Gòn"
                        ),
                        Food(
                            id = "2",
                            name = "Phở Bò Hà Nội",
                            category = "Soup",
                            area = "Vietnam",
                            image = "https://via.placeholder.com/300?text=Pho+Bo",
                            tags = "noodle, soup, beef",
                            instructions = "Phở là một món ăn phổ biến của Hà Nội"
                        ),
                        Food(
                            id = "3",
                            name = "Bánh Mì Thịt Nguội",
                            category = "Sandwich",
                            area = "Vietnam",
                            image = "https://via.placeholder.com/300?text=Banh+Mi",
                            tags = "bread, sandwich",
                            instructions = "Bánh mì là một bánh sandwich Việt Nam"
                        ),
                        Food(
                            id = "4",
                            name = "Chả Cá Lã Vọng",
                            category = "Fish",
                            area = "Vietnam",
                            image = "https://via.placeholder.com/300?text=Cha+Ca",
                            tags = "fish, turmeric",
                            instructions = "Chả cá là một đặc sản của Hà Nội"
                        ),
                        Food(
                            id = "5",
                            name = "Gỏi Cuốn Tôm Thịt",
                            category = "Appetizer",
                            area = "Vietnam",
                            image = "https://via.placeholder.com/300?text=Goi+Cuon",
                            tags = "shrimp, pork, roll",
                            instructions = "Gỏi cuốn là một món khai vị Việt Nam"
                        )
                    )

                    for (food in sampleFoods) {
                        foodsRef.child(food.id).setValue(food)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
