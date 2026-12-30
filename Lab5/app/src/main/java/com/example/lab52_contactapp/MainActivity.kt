package com.example.lab52_contactapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lab52_contactapp.ui.ContactNavHost
import com.example.lab52_contactapp.ui.theme.Lab52ContactAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab52ContactAppTheme {
                ContactNavHost()
            }
        }
    }
}
