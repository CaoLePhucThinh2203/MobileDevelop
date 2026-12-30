package com.example.lab32_calculator_jetpackcompose

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.lab32_calculator_jetpackcompose.ui.CalculatorScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lab32_calculator_jetpackcompose.ui.theme.Lab32CalculatorJetpackComposeTheme
import com.example.lab32_calculator_jetpackcompose.ui.AppHeader
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lab32_calculator_jetpackcompose.ui.AppNavigation
import com.example.lab32_calculator_jetpackcompose.ui.CalculatorViewModel
import com.example.lab32_calculator_jetpackcompose.ui.Routes

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab32CalculatorJetpackComposeTheme {
                CalculatorApp()
            }
        }
    }
}

@Composable
fun CalculatorApp() {
    val navController = rememberNavController()
    // ViewModel tạo ở đây nên gắn với Activity: một bản duy nhất dùng chung cho cả 3 màn hình
    val viewModel: CalculatorViewModel = viewModel()
    val backStackEntry by navController.currentBackStackEntryAsState()

    val subtitle = when (backStackEntry?.destination?.route) {
        Routes.HISTORY -> "HistoryActivity"
        Routes.DETAIL -> "DetailActivity"
        else -> "MainActivity"
    }

    Scaffold(
        topBar = { AppHeader(subtitle = subtitle) }
    ) { innerPadding ->
        AppNavigation(
            navController = navController,
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}