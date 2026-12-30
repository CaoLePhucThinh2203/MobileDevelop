package com.example.lab32_calculator_jetpackcompose.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.lab32_calculator_jetpackcompose.model.Calculation
import com.example.lab32_calculator_jetpackcompose.model.Operation
import com.example.lab32_calculator_jetpackcompose.model.expression
import com.example.lab32_calculator_jetpackcompose.model.formatNumber

object Routes {
    const val CALCULATOR = "calculator"
    const val HISTORY = "history"
    const val DETAIL = "detail/{id}"
    fun detail(id: Long) = "detail/$id"
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = Routes.CALCULATOR,
        modifier = modifier
    ) {
        composable(Routes.CALCULATOR) {
            CalculatorScreen(
                history = viewModel.history,
                reuseRequest = viewModel.reuseRequest,
                onCalculate = { a, b, op -> viewModel.calculate(a, b, op) },
                onReuseConsumed = { viewModel.consumeReuse() },
                onItemClick = { navController.navigate(Routes.detail(it.id)) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                items = viewModel.history,
                onItemClick = { navController.navigate(Routes.detail(it.id)) },
                onDelete = { viewModel.delete(it.id) },
                onClearAll = { viewModel.clearAll() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            val item = viewModel.find(id)
            if (item != null) {
                DetailScreen(
                    item = item,
                    onReuse = {
                        viewModel.requestReuse(item)
                        navController.popBackStack(Routes.CALCULATOR, inclusive = false)
                    },
                    onShare = { shareResult(context, item) },
                    onDelete = {
                        viewModel.delete(item.id)
                        navController.popBackStack()
                    },
                    onOpenReference = { openReference(context, item.operation) }
                )
            }
        }
    }
}

private fun shareResult(context: Context, item: Calculation) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Kết quả phép tính")
        putExtra(Intent.EXTRA_TEXT, "${item.expression} = ${formatNumber(item.result)}")
    }
    try {
        context.startActivity(Intent.createChooser(send, "Chia sẻ kết quả"))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Không có ứng dụng nào để chia sẻ", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Chia sẻ thất bại", Toast.LENGTH_SHORT).show()
    }
}

private fun openReference(context: Context, op: Operation) {
    val url = when (op) {
        Operation.ADD -> "https://en.wikipedia.org/wiki/Addition"
        Operation.SUBTRACT -> "https://en.wikipedia.org/wiki/Subtraction"
        Operation.MULTIPLY -> "https://en.wikipedia.org/wiki/Multiplication"
        Operation.DIVIDE -> "https://en.wikipedia.org/wiki/Division_(mathematics)"
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Không tìm thấy trình duyệt", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Không mở được trang tài liệu", Toast.LENGTH_SHORT).show()
    }
}