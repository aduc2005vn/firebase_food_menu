package com.example.foodmenu.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodmenu.firebase.FirebaseService
import com.example.foodmenu.model.Food
import com.example.foodmenu.ui.state.FoodUiState
import com.example.foodmenu.utils.NetworkUtils
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class FoodViewModel(application: Application) : AndroidViewModel(application) {
    private val _foodUiState = mutableStateOf<FoodUiState>(FoodUiState.Loading)
    val foodUiState: State<FoodUiState> = _foodUiState

    private val _isNetworkAvailable = mutableStateOf(true)
    val isNetworkAvailable: State<Boolean> = _isNetworkAvailable

    init {
        // Initialize sample data on first run
        FirebaseService.initializeSampleData()
        
        // Listen to network changes in real-time
        NetworkUtils.observeNetworkStatus(getApplication())
            .onEach { isAvailable ->
                _isNetworkAvailable.value = isAvailable
                // Automatically fetch when network becomes available
                if (isAvailable) {
                    fetchFoods()
                } else {
                    // Show network error immediately
                    _foodUiState.value = FoodUiState.Error("📡 Mất kết nối mạng. Vui lòng kiểm tra kết nối Internet.")
                }
            }
            .launchIn(viewModelScope)
        
        fetchFoods()
    }

    fun fetchFoods() {
        viewModelScope.launch {
            // Check network first
            if (!NetworkUtils.isNetworkAvailable(getApplication())) {
                _foodUiState.value = FoodUiState.Error("📡 Mất kết nối mạng. Vui lòng kiểm tra kết nối Internet.")
                return@launch
            }
            
            _foodUiState.value = FoodUiState.Loading
            try {
                FirebaseService.getFoodsFlow()
                    .catch { e ->
                        _foodUiState.value = FoodUiState.Error(
                            "Lỗi: ${e.message ?: "Không thể kết nối đến máy chủ"}"
                        )
                    }
                    .collect { foods ->
                        if (foods.isEmpty()) {
                            _foodUiState.value = FoodUiState.Error("Không tìm thấy dữ liệu. Vui lòng thử lại.")
                        } else {
                            _foodUiState.value = FoodUiState.Success(foods)
                        }
                    }
            } catch (e: Exception) {
                _foodUiState.value = FoodUiState.Error(
                    "Lỗi: ${e.message ?: "Không thể kết nối đến máy chủ"}"
                )
            }
        }
    }

    fun updateFood(foodId: String, food: Food) {
        viewModelScope.launch {
            try {
                FirebaseService.updateFood(foodId, food)
                // Refresh the list after update
                fetchFoods()
            } catch (e: Exception) {
                _foodUiState.value = FoodUiState.Error("Lỗi cập nhật: ${e.message}")
            }
        }
    }

    fun createFood(food: Food) {
        viewModelScope.launch {
            try {
                FirebaseService.addFood(food)
                // Refresh the list after create
                fetchFoods()
            } catch (e: Exception) {
                _foodUiState.value = FoodUiState.Error("Lỗi tạo mới: ${e.message}")
            }
        }
    }

    fun deleteFood(foodId: String) {
        viewModelScope.launch {
            try {
                FirebaseService.deleteFood(foodId)
                // Refresh the list after delete
                fetchFoods()
            } catch (e: Exception) {
                _foodUiState.value = FoodUiState.Error("Lỗi xóa: ${e.message}")
            }
        }
    }

    fun retry() {
        fetchFoods()
    }
}
