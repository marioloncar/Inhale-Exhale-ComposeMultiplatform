package com.autogenie.inhaleexhale

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.autogenie.inhaleexhale.core.util.TTS
import com.autogenie.inhaleexhale.core.util.createDataStore
import com.autogenie.inhaleexhale.data.generator.GeminiNanoExerciseGenerator

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        TTS.initialize(platformContext = this)
        AppContainer.initialize(
            dataStore = createDataStore(applicationContext),
            onDeviceGenerator = GeminiNanoExerciseGenerator(),
        )

        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}