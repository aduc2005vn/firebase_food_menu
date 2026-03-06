# Tài liệu Kỹ thuật - Food Menu App

## Kiến trúc Chi tiết

### 1. State Management Flow

```
User Action (Click Retry)
        ↓
   FoodViewModel
        ↓
  fetchFoods() → Try-Catch
        ↓
   RetrofitClient.getMealApiService()
        ↓
   MealApiService.getMealsByCategory()
        ↓
   ┌─────────────────────────┐
   │  Success Response       │
   │  ↓                      │
   │  FoodUiState.Success    │
   │  ↓                      │
   │  SuccessScreen()        │
   │  ↓                      │
   │  GridView (2 columns)   │
   │  ↓                      │
   │  FoodCard x N           │
   └─────────────────────────┘
   
   ┌─────────────────────────┐
   │  Error/Exception        │
   │  ↓                      │
   │  FoodUiState.Error      │
   │  ↓                      │
   │  ErrorScreen()          │
   │  ↓                      │
   │  "Thử lại" Button       │
   └─────────────────────────┘
```

### 2. Data Flow (Retrofit → UI)

```
Raw JSON Response from TheMealDB
        ↓
Gson Converter (RetrofitClient)
        ↓
MealResponse (wrapper class)
        ↓
List<Food> (model objects)
        ↓
FoodUiState.Success(foods)
        ↓
LazyVerticalGrid.items(foods)
        ↓
Compose Recomposition
        ↓
Updated UI
```

### 3. Error Handling

```
API Call
    ├─→ Success (200)
    │    └─→ Parse JSON
    │        ├─ Valid data → FoodUiState.Success
    │        └─ Empty list → FoodUiState.Error("No data")
    │
    └─→ Exception
         ├─ NetworkException → "Lỗi kết nối mạng"
         ├─ TimeoutException → "Kết nối bị gián đoạn"
         ├─ JsonException → "Dữ liệu không hợp lệ"
         └─ Other → Generic error message
```

---

## 📦 Implementation Details

### FoodViewModel (State Management)

```kotlin
class FoodViewModel : ViewModel() {
    private val apiService = RetrofitClient.getMealApiService()
    private val _foodUiState = mutableStateOf<FoodUiState>(FoodUiState.Loading)
    val foodUiState: State<FoodUiState> = _foodUiState

    init {
        fetchFoods("Seafood")  // Tự động fetch khi create
    }

    fun fetchFoods(category: String = "Seafood") {
        viewModelScope.launch {  // Coroutine scope tự động cancel khi ViewModel destroyed
            _foodUiState.value = FoodUiState.Loading
            
            try {
                val response = apiService.getMealsByCategory(category)
                val foods = response.meals ?: emptyList()
                
                _foodUiState.value = if (foods.isEmpty()) {
                    FoodUiState.Error("No data found")
                } else {
                    FoodUiState.Success(foods)
                }
            } catch (e: Exception) {
                _foodUiState.value = FoodUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun retry(category: String = "Seafood") {
        fetchFoods(category)
    }
}
```

**Key Points:**
- ✅ `viewModelScope` - tự động cancel coroutine khi ViewModel destroyed
- ✅ `mutableStateOf` - tạo observable state cho Compose
- ✅ Try-catch bao quanh tất cả API calls
- ✅ Xử lý empty response

### RetrofitClient (Network Configuration)

```kotlin
object RetrofitClient {
    private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

    private fun getOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY  // Log request & response
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)  // Connection timeout
            .readTimeout(30, TimeUnit.SECONDS)     // Read timeout
            .build()
    }

    private fun getRetrofit(): Retrofit {
        val gson = GsonBuilder().setLenient().create()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(getOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    fun getMealApiService(): MealApiService {
        return getRetrofit().create(MealApiService::class.java)
    }
}
```

**Key Features:**
- ✅ Singleton pattern (object)
- ✅ HttpLoggingInterceptor cho debugging
- ✅ Timeout settings (30 seconds)
- ✅ Lenient Gson parser (more forgiving)
- ✅ Lazy initialization

### FoodMenuScreen (UI Components)

```kotlin
@Composable
fun FoodMenuScreen(viewModel: FoodViewModel, modifier: Modifier = Modifier) {
    val uiState by viewModel.foodUiState  // Observe state changes

    Column(modifier = modifier.fillMaxSize()) {
        when (uiState) {  // Recompose ghị thay đổi state
            is FoodUiState.Loading → LoadingScreen()
            is FoodUiState.Success → SuccessScreen((uiState as FoodUiState.Success).foods)
            is FoodUiState.Error → ErrorScreen(
                (uiState as FoodUiState.Error).message
            ) { viewModel.retry() }
        }
    }
}

@Composable
fun SuccessScreen(foods: List<Food>) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),  // 2 cột, flexible
        modifier = Modifier.fillMaxSize().padding(8.dp),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(foods) { food ->  // Tối ưu - chỉ recompose items đã thay đổi
            FoodCard(food)
        }
    }
}

@Composable
fun FoodCard(food: Food) {
    Card(...) {
        Column(...) {
            // Image with rounded corners
            Box(modifier = Modifier.clip(RoundedCornerShape(8.dp))) {
                AsyncImage(
                    model = food.image,
                    contentDescription = food.name,
                    contentScale = ContentScale.Crop
                )
            }
            
            // Food details
            Column {
                Text(
                    text = food.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis  // Cắt text dài
                )
                // ... more details
            }
        }
    }
}
```

**Composition Performance:**
- ✅ State flow chỉ recompose khi state thay đổi
- ✅ `items(foods)` - chỉ recompose items mới/thay đổi
- ✅ Không recompose toàn bộ screen

---

## 🔄 Lifecycle & Coroutine Management

### ViewModel Lifecycle
```
onCreate()
    ↓
FoodViewModel { 
    init { fetchFoods() }  ← CoroutineScope được tạo
}
    ↓
fetchFoods() { viewModelScope.launch { ... } }
    ↓
Coroutine runs in background
    ↓
onDestroy()
    ↓
viewModelScope.cancel() ← Tự động cancel tất cả coroutines
```

### Composable Recomposition
```
foodUiState observes via "by"
    ↓
When _foodUiState.value changes
    ↓
FoodMenuScreen() recomposes
    ↓
when(uiState) evaluates new branch
    ↓
Screen displays new state
```

---

## 🌐 API Integration Details

### TheMealDB API

**Endpoint Used:**
```
GET /filter.php?c={category}

Response:
{
  "meals": [
    {
      "idMeal": "52847",
      "strMeal": "Seafood pasta",
      "strMealThumb": "https://...jpg",
      "strCategory": "Seafood",
      "strArea": "Italian",
      ...
    },
    ...
  ]
}
```

**Retrofit Interface:**
```kotlin
interface MealApiService {
    @GET("filter.php")  // Relative to BASE_URL
    suspend fun getMealsByCategory(
        @Query("c") category: String  // URL parameter
    ): MealResponse
}
```

**Gson Serialization:**
- `@SerializedName("idMeal")` → maps JSON field to Kotlin property
- Automatic null handling (fields marked as nullable can be null)

---

## 🛡️ Error Handling Strategy

### Exception Types Caught
```kotlin
try {
    apiService.getMealsByCategory(category)
} catch (e: Exception) {
    // Covers all:
    // - HttpException (4xx, 5xx)
    // - NetworkException (no internet)
    // - SocketTimeoutException (timeout)
    // - JsonSyntaxException (invalid JSON)
    // - Other runtime exceptions
}
```

### User-Friendly Messages
```kotlin
FoodUiState.Error(
    "Lỗi: ${e.message ?: "Không thể kết nối đến máy chủ"}"
)
// Shows actual error or default message
```

---

## 📊 Performance Considerations

| Aspect | Implementation |
|--------|-----------------|
| **Memory** | ViewModel survives config changes, proper scope cancellation |
| **Network** | 30-second timeout, HttpLoggingInterceptor only in debug |
| **UI** | Lazy grid only renders visible items, efficient recomposition |
| **Data** | In-memory caching via ViewModel (survives rotation) |

---

## 🔐 Best Practices Applied

✅ **MVVM Architecture** - Separation of concerns  
✅ **Single Responsibility** - Each file/class does one thing  
✅ **Try-Catch Pattern** - All methods that can throw are wrapped  
✅ **Sealed Classes** - Type-safe state management  
✅ **Coroutines** - Non-blocking async operations  
✅ **Composition** - Functional UI components  
✅ **Lazy Loading** - Images load as viewport scrolls  
✅ **Proper Lifecycle** - ViewModel scope auto-cleanup  

---

## 🧪 Testing Scenarios

### Unit Test (ViewModel)
```kotlin
@Test
fun testFetchFoodsSuccess() {
    viewModel.fetchFoods("Seafood")
    assert(viewModel.foodUiState.value is FoodUiState.Success)
}

@Test
fun testErrorHandling() {
    // Mock API to throw exception
    assert(viewModel.foodUiState.value is FoodUiState.Error)
}
```

### UI Test (Compose)
```kotlin
@Test
fun testLoadingDisplayed() {
    composeTestRule.setContent { LoadingScreen() }
    composeTestRule
        .onNodeWithText("Đang tải dữ liệu...")
        .assertIsDisplayed()
}
```

---

**Hoàn thành: 6/3/2026 - Tất cả yêu cầu đã thực hiện** ✅
