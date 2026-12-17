package com.autogenie.inhaleexhale.feature.home.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.autogenie.inhaleexhale.data.generator.domain.MAX_MOOD_LENGTH

@Composable
fun AiMoodPrompt(
    primaryColor: Color,
    isGenerating: Boolean,
    message: String?,
    onGenerate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var mood by rememberSaveable { mutableStateOf("") }
    val canSubmit = mood.isNotBlank() && !isGenerating

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        color = primaryColor.copy(alpha = 0.12f),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = primaryColor)
                Spacer(Modifier.width(8.dp))
                Text("How do you feel?", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.size(12.dp))

            OutlinedTextField(
                value = mood,
                onValueChange = { mood = it.take(MAX_MOOD_LENGTH) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. anxious before a presentation") },
                enabled = !isGenerating,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (canSubmit) onGenerate(mood) }),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor),
            )

            Spacer(Modifier.size(12.dp))

            Button(
                onClick = { onGenerate(mood) },
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Creating your exercise…")
                } else {
                    Text("Create my exercise")
                }
            }

            if (message != null) {
                Spacer(Modifier.size(8.dp))
                Text(message, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.size(8.dp))
            Text(
                "Not medical advice. Stop if you feel dizzy.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }
    }
}
