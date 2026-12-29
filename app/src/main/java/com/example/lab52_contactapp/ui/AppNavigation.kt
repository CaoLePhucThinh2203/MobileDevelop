package com.example.lab52_contactapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lab52_contactapp.ContactApplication
import com.example.lab52_contactapp.viewmodel.ContactViewModel

object Routes {
    const val GRAPH = "contacts_graph"
    const val MAIN = "main"
    const val ADD = "add"
    const val DETAIL = "detail/{id}"
    const val EDIT = "edit/{id}"
    const val ARG_ID = "id"

    fun detail(id: Int) = "detail/$id"
    fun edit(id: Int) = "edit/$id"
}

/** ViewModel dùng chung, gắn với navigation graph (không phải với từng màn hình). */
@Composable
private fun NavBackStackEntry.sharedContactViewModel(navController: NavHostController): ContactViewModel {
    val graphEntry = remember(this) { navController.getBackStackEntry(Routes.GRAPH) }
    val app = LocalContext.current.applicationContext as ContactApplication
    return viewModel(graphEntry, factory = ContactViewModel.Factory(app.repository))
}

private val idArgument = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })

@Composable
fun ContactNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.GRAPH) {
        navigation(startDestination = Routes.MAIN, route = Routes.GRAPH) {

            composable(Routes.MAIN) { entry ->
                MainScreen(
                    viewModel = entry.sharedContactViewModel(navController),
                    onOpenDetail = { id -> navController.navigate(Routes.detail(id)) },
                    onAddContact = { navController.navigate(Routes.ADD) }
                )
            }

            composable(Routes.DETAIL, arguments = idArgument) { entry ->
                val id = entry.arguments?.getInt(Routes.ARG_ID) ?: 0
                DetailScreen(
                    viewModel = entry.sharedContactViewModel(navController),
                    contactId = id,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Routes.edit(it)) },
                    // Xóa xong: về thẳng Main
                    onDeleted = { navController.popBackStack(Routes.MAIN, inclusive = false) }
                )
            }

            composable(Routes.ADD) { entry ->
                AddContactScreen(
                    viewModel = entry.sharedContactViewModel(navController),
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }       // Add -> Main
                )
            }

            composable(Routes.EDIT, arguments = idArgument) { entry ->
                val id = entry.arguments?.getInt(Routes.ARG_ID) ?: 0
                EditContactScreen(
                    viewModel = entry.sharedContactViewModel(navController),
                    contactId = id,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }       // Edit -> Details
                )
            }
        }
    }
}
