package com.example.foodmenu.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.foodmenu.model.Food
import com.example.foodmenu.ui.state.FoodUiState
import com.example.foodmenu.ui.viewmodel.FoodViewModel
import java.io.File

@Composable
fun FoodMenuScreen(
    viewModel: FoodViewModel,
    modifier: Modifier = Modifier,
    onFoodClick: (String, Food) -> Unit = { _, _ -> },
    onAddFoodClick: () -> Unit = {}
) {
    val uiState by viewModel.foodUiState

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddFoodClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Food", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState) {
                is FoodUiState.Loading -> {
                    LoadingScreen()
                }
                is FoodUiState.Success -> {
                    val foods = (uiState as FoodUiState.Success).foods
                    SuccessScreen(foods, onFoodClick)
                }
                is FoodUiState.Error -> {
                    val errorMessage = (uiState as FoodUiState.Error).message
                    ErrorScreen(errorMessage) {
                        viewModel.retry()
                    }
                }
            }
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Đang tải dữ liệu...",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun SuccessScreen(foods: List<Food>, onFoodClick: (String, Food) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(foods) { food ->
            FoodCard(food) {
                onFoodClick(food.id, food)
            }
        }
    }
}

@Composable
fun FoodCard(food: Food, onClick: () -> Unit = {}) {
    val context = LocalContext.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Image with rounded corners
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val imageModel = getImageModel(context, food.image)
                AsyncImage(
                    model = imageModel,
                    contentDescription = food.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Food details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!food.category.isNullOrEmpty()) {
                    Text(
                        text = "Loại: ${food.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!food.area.isNullOrEmpty()) {
                    Text(
                        text = "Khu vực: ${food.area}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ErrorScreen(errorMessage: String, onRetry: () -> Unit) {
    val isNetworkError = errorMessage.contains("mạng", ignoreCase = true) || 
                         errorMessage.contains("kết nối", ignoreCase = true)
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Network Error Icon Text
            if (isNetworkError) {
                Text(
                    text = "📡",
                    style = MaterialTheme.typography.displayLarge,
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                )
            }
            
            Text(
                text = if (isNetworkError) "Mất kết nối mạng" else "⚠️ Có lỗi xảy ra",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 24.dp),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )

            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Thử lại",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

/**
 * Helper function to get image model for AsyncImage
 * If imageName is a local file, return file path
 * Otherwise return URL as-is
 */
private fun getImageModel(context: android.content.Context, imageName: String?): Any? {
    if (imageName.isNullOrEmpty()) return null
    
    // Check if it's a local file (doesn't start with http and doesn't have data:)
    if (!imageName.startsWith("http") && !imageName.startsWith("data:")) {
        // Try to load from local storage
        val imagesDir = File(context.filesDir, "food_images")
        val imageFile = File(imagesDir, imageName)
        if (imageFile.exists()) {
            return imageFile
        }
    }
    
    // Otherwise return as URL
    return imageName
}
