package com.example.myapplication001.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.myapplication001.data.repository.CartRepository
import com.example.myapplication001.data.repository.ProductRepository
import com.example.myapplication001.data.repository.UserRepository
import com.example.myapplication001.ui.screens.CartScreen
import com.example.myapplication001.ui.screens.CheckoutScreen
import com.example.myapplication001.ui.screens.HomeScreen
import com.example.myapplication001.ui.screens.LoginScreen
import com.example.myapplication001.ui.screens.ProductDetailScreen
import com.example.myapplication001.ui.screens.ProfileScreen
import com.example.myapplication001.ui.screens.RegisterScreen

@Composable
fun NavigationGraph(
    navController: NavHostController,
    userRepository: UserRepository,
    productRepository: ProductRepository,
    cartRepository: CartRepository,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {
        composable("login") {
            LoginScreen(
                userRepository = userRepository,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") {
                            inclusive = true
                        }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        composable("register") {
            RegisterScreen(
                userRepository = userRepository,
                onRegisterSuccess = {
                    navController.navigate("login") {
                        popUpTo("register") {
                            inclusive = true
                        }
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable("home") {
            HomeScreen(
                productRepository = productRepository,
                cartRepository = cartRepository,
                onProductClick = { product ->
                    navController.navigate("detail/${product.id}")
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo("home") {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable("detail/{productId}") { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            val product = productRepository.getProductById(productId)
            if (product != null) {
                ProductDetailScreen(
                    product = product,
                    cartRepository = cartRepository,
                    onBackClick = { navController.popBackStack() },
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo("home") {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }

        composable("cart") {
            CartScreen(
                cartRepository = cartRepository,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo("home") {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable("checkout") {
            CheckoutScreen(
                userRepository = userRepository,
                cartRepository = cartRepository,
                onBackClick = { navController.popBackStack() },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo("home") {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable("profile") {
            ProfileScreen(
                userRepository = userRepository,
                cartRepository = cartRepository,
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") {
                            inclusive = true
                        }
                    }
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo("home") {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
