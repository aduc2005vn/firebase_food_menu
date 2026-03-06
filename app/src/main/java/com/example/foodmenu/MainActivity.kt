package com.example.foodmenu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.foodmenu.model.Food
import com.example.foodmenu.ui.navigation.Screen
import com.example.foodmenu.ui.screen.FoodDetailScreen
import com.example.foodmenu.ui.screen.FoodMenuScreen
import com.example.foodmenu.ui.screen.AddFoodScreen
import com.example.foodmenu.ui.theme.FoodMenuTheme
import com.example.foodmenu.ui.viewmodel.FoodViewModel
import com.example.foodmenu.ui.viewmodel.FoodViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodMenuTheme {
                FoodMenuApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodMenuApp(
    viewModel: FoodViewModel = viewModel(factory = FoodViewModelFactory(androidx.compose.ui.platform.LocalContext.current.applicationContext as android.app.Application))
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.FoodList.route) {
        composable(Screen.FoodList.route) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = "TH3 - Vũ Anh Đức - 2351060432",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                            )
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            titleContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            ) { innerPadding ->
                FoodMenuScreen(
                    viewModel = viewModel,
                    modifier = Modifier,
                    onFoodClick = { foodId, _ ->
                        navController.navigate(Screen.FoodDetail.createRoute(foodId))
                    },
                    onAddFoodClick = {
                        navController.navigate(Screen.AddFood.route())
                    }
                )
            }
        }

        composable(
            route = Screen.FoodDetail.route,
            arguments = listOf(
                navArgument("foodId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val foodId = backStackEntry.arguments?.getString("foodId") ?: return@composable
            
            // Get the food from the current state in ViewModel
            val foods = when (val state = viewModel.foodUiState.value) {
                is com.example.foodmenu.ui.state.FoodUiState.Success -> state.foods
                else -> emptyList()
            }
            val food = foods.find { it.id == foodId }

            FoodDetailScreen(
                foodId = foodId,
                food = food,
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onFoodDeleted = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.AddFood.route) {
            AddFoodScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onFoodCreated = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FoodMenuAppPreview() {
    FoodMenuTheme {
        FoodMenuApp()
    }
}
