package com.example.foodmenu.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.foodmenu.firebase.ImageUploader
import com.example.foodmenu.firebase.LocalImageStorage
import com.example.foodmenu.model.Food
import com.example.foodmenu.ui.viewmodel.FoodViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDetailScreen(
    foodId: String,
    food: Food?,
    viewModel: FoodViewModel,
    onBackClick: () -> Unit,
    onFoodDeleted: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isEditing by remember { mutableStateOf(false) }
    var editedFood by remember { mutableStateOf(food ?: Food("", "", "", "", "", "", "")) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Chỉnh sửa món ăn" else food?.name ?: "Chi tiết",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        isEditing = false
                        onBackClick()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (!isEditing) {
                        IconButton(onClick = { isEditing = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = {
                            // Delete image file from local storage first
                            if (!food?.image.isNullOrEmpty()) {
                                coroutineScope.launch {
                                    ImageUploader.deleteImage(context, food!!.image!!)
                                }
                            }
                            viewModel.deleteFood(foodId)
                            onFoodDeleted()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        if (food != null) {
            if (isEditing) {
                EditFoodScreen(
                    food = editedFood,
                    onFoodChange = { editedFood = it },
                    onSave = {
                        viewModel.updateFood(foodId, editedFood)
                        isEditing = false
                    },
                    onCancel = { isEditing = false },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                ViewFoodScreen(
                    food = food,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Không tìm thấy dữ liệu")
            }
        }
    }
}

@Composable
fun ViewFoodScreen(food: Food, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            val imageModel = getImageModel(context, food.image)
            AsyncImage(
                model = imageModel,
                contentDescription = food.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Details
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DetailItem("Tên", food.name)
            DetailItem("Loại", food.category ?: "N/A")
            DetailItem("Khu vực", food.area ?: "N/A")
            DetailItem("Tags", food.tags ?: "N/A")
            
            if (!food.instructions.isNullOrEmpty()) {
                Text(
                    text = "Hướng dẫn nấu nướng:",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    text = food.instructions,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }
        }
    }
}

@Composable
fun EditFoodScreen(
    food: Food,
    onFoodChange: (Food) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            errorMessage = null
            successMessage = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Error Message
        if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "❌ ${errorMessage}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        
        // Success Message
        if (successMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✅ ${successMessage}",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Image Preview & Picker
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            if (selectedImageUri != null) {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = "Selected image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else if (!food.image.isNullOrEmpty()) {
                val imageModel = getImageModel(context, food.image)
                AsyncImage(
                    model = imageModel,
                    contentDescription = food.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Chưa chọn ảnh")
                }
            }
        }

        // Pick Image Button
        Button(
            onClick = { imagePicker.launch("image/*") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text("Chọn ảnh từ thư viện")
        }

        // Name
        OutlinedTextField(
            value = food.name,
            onValueChange = { onFoodChange(food.copy(name = it)) },
            label = { Text("Tên món ăn") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading
        )

        // Category
        OutlinedTextField(
            value = food.category ?: "",
            onValueChange = { onFoodChange(food.copy(category = it)) },
            label = { Text("Loại") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading
        )

        // Area
        OutlinedTextField(
            value = food.area ?: "",
            onValueChange = { onFoodChange(food.copy(area = it)) },
            label = { Text("Khu vực") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading
        )

        // Tags
        OutlinedTextField(
            value = food.tags ?: "",
            onValueChange = { onFoodChange(food.copy(tags = it)) },
            label = { Text("Tags") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading
        )

        // Instructions
        OutlinedTextField(
            value = food.instructions ?: "",
            onValueChange = { onFoodChange(food.copy(instructions = it)) },
            label = { Text("Hướng dẫn nấu nướng") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            maxLines = 5,
            enabled = !isUploading
        )

        // Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                enabled = !isUploading
            ) {
                Text("Hủy")
            }
            
            if (isUploading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .padding(8.dp)
                )
            } else {
                Button(
                    onClick = {
                        isUploading = true
                        errorMessage = null
                        successMessage = null
                        coroutineScope.launch {
                            try {
                                if (selectedImageUri != null) {
                                    successMessage = "Đang upload ảnh..."
                                    val uploadedUrl = ImageUploader.uploadImage(
                                        context,
                                        selectedImageUri!!,
                                        food.id
                                    )
                                    if (uploadedUrl != null) {
                                        onFoodChange(food.copy(image = uploadedUrl))
                                        successMessage = "Upload ảnh thành công!"
                                    } else {
                                        errorMessage = "Upload ảnh thất bại. Thử lại!"
                                    }
                                } else {
                                    successMessage = "Không có ảnh được chọn, lưu với ảnh cũ."
                                }
                                onSave()
                            } catch (e: Exception) {
                                errorMessage = "Lỗi: ${e.message}"
                            } finally {
                                isUploading = false
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Lưu")
                }
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/**
 * Helper function to get image model for AsyncImage
 * If imageName is a local file, return file path URI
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodScreen(
    viewModel: FoodViewModel,
    onBackClick: () -> Unit,
    onFoodCreated: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    
    // New food with empty values
    var newFood by remember {
        mutableStateOf(
            Food(
                id = System.currentTimeMillis().toString(),
                name = "",
                category = "",
                area = "",
                image = "",
                tags = "",
                instructions = ""
            )
        )
    }
    
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            errorMessage = null
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Thêm môn ăn mới",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Error Message
            if (errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "❌ ${errorMessage}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            
            // Success Message
            if (successMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✅ ${successMessage}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Image Preview & Picker
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                if (selectedImageUri != null) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Selected image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (!newFood.image.isNullOrEmpty()) {
                    val imageModel = getImageModel(context, newFood.image)
                    AsyncImage(
                        model = imageModel,
                        contentDescription = newFood.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Chưa chọn ảnh")
                    }
                }
            }

            // Pick Image Button
            Button(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isUploading
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("Chọn ảnh từ thư viện")
            }

            // Name
            OutlinedTextField(
                value = newFood.name,
                onValueChange = { newFood = newFood.copy(name = it) },
                label = { Text("Tên món ăn") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isUploading
            )

            // Category
            OutlinedTextField(
                value = newFood.category ?: "",
                onValueChange = { newFood = newFood.copy(category = it) },
                label = { Text("Loại") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isUploading
            )

            // Area
            OutlinedTextField(
                value = newFood.area ?: "",
                onValueChange = { newFood = newFood.copy(area = it) },
                label = { Text("Khu vực") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isUploading
            )

            // Tags
            OutlinedTextField(
                value = newFood.tags ?: "",
                onValueChange = { newFood = newFood.copy(tags = it) },
                label = { Text("Tags") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isUploading
            )

            // Instructions
            OutlinedTextField(
                value = newFood.instructions ?: "",
                onValueChange = { newFood = newFood.copy(instructions = it) },
                label = { Text("Hướng dẫn nấu nướng") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                maxLines = 5,
                enabled = !isUploading
            )

            // Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBackClick,
                    modifier = Modifier.weight(1f),
                    enabled = !isUploading
                ) {
                    Text("Hủy")
                }
                
                if (isUploading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .padding(8.dp)
                    )
                } else {
                    Button(
                        onClick = {
                            if (newFood.name.isEmpty()) {
                                errorMessage = "Vui lòng nhập tên môn ăn"
                                return@Button
                            }
                            isUploading = true
                            errorMessage = null
                            successMessage = null
                            coroutineScope.launch {
                                try {
                                    if (selectedImageUri != null) {
                                        successMessage = "Đang upload ảnh..."
                                        val uploadedUrl = ImageUploader.uploadImage(
                                            context,
                                            selectedImageUri!!,
                                            newFood.id
                                        )
                                        if (uploadedUrl != null) {
                                            newFood = newFood.copy(image = uploadedUrl)
                                            successMessage = "Upload ảnh thành công!"
                                        } else {
                                            errorMessage = "Upload ảnh thất bại. Thử lại!"
                                        }
                                    } else {
                                        successMessage = "Tạo mới thành công!"
                                    }
                                    viewModel.createFood(newFood)
                                    onFoodCreated()
                                } catch (e: Exception) {
                                    errorMessage = "Lỗi: ${e.message}"
                                } finally {
                                    isUploading = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Tạo mới")
                    }
                }
            }
        }
    }
}
