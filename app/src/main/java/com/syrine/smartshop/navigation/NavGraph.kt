package com.syrine.smartshop.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable
import com.syrine.smartshop.cart.CartViewModel
import com.syrine.smartshop.ui.LoginScreen
import com.syrine.smartshop.ui.HomeScreen
import com.syrine.smartshop.ui.AddProductScreen
import com.syrine.smartshop.ui.CartScreen

@Composable
fun AppNav() {
    val navController = rememberNavController()

    // ✅ Créer UNE SEULE instance du CartViewModel partagée entre tous les écrans
    val sharedCartViewModel: CartViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(onSuccess = { navController.navigate("home") })
        }
        composable("home") {
            HomeScreen(
                navController = navController,
                cartViewModel = sharedCartViewModel  // ✅ Passer le ViewModel partagé
            )
        }
        composable("addProduct") {
            AddProductScreen(onDone = { navController.popBackStack() })
        }
        composable("cart") {
            CartScreen(
                viewModel = sharedCartViewModel,  // ✅ Passer le même ViewModel
                onOrderSuccess = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}