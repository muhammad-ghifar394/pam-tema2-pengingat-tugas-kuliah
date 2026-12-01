
package com.example.pengingattugaskuliah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.pengingattugaskuliah.db.DatabaseDriverFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val driverFactory = DatabaseDriverFactory(applicationContext)

        setContent {
            App(
                apiKey = BuildConfig.GEMINI_API_KEY,
                driverFactory = driverFactory
            )
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App(
        apiKey = "",
        driverFactory = DatabaseDriverFactory(
            androidx.compose.ui.platform.LocalContext.current
        )
    )
}
