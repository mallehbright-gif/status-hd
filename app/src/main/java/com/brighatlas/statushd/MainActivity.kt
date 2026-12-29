package com.brighatlas.statushd

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StatusHdScreen() }
    }
}

@Composable
private fun StatusHdScreen() {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedMime by remember { mutableStateOf<String?>(null) }
    var caption by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Choose a photo or video to get started.") }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedUri = uri
        if (uri != null) {
            selectedMime = context.contentResolver.getType(uri) ?: "image/*"
            message = "Media selected. Add a caption, then share to WhatsApp."
        } else {
            message = "No media selected."
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("STATUS HD", style = MaterialTheme.typography.headlineMedium)
                Text("Prepare your media for WhatsApp Status.")
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (selectedUri == null) "No media selected" else "Media ready to share")
                        Text(message, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { Text("Choose photo") }
                    OutlinedButton(onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    }) { Text("Choose video") }
                }
                Text("Caption")
                BasicTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    modifier = Modifier.fillMaxWidth().height(90.dp).padding(12.dp),
                    decorationBox = { inner ->
                        if (caption.isEmpty()) Text("Write your status caption…")
                        inner()
                    }
                )
                Button(
                    enabled = selectedUri != null,
                    onClick = {
                        val uri = selectedUri ?: return@Button
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = selectedMime ?: "*/*"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            if (caption.isNotBlank()) putExtra(Intent.EXTRA_TEXT, caption)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            setPackage("com.whatsapp")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            message = "WhatsApp could not be opened. Check that WhatsApp is installed."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Share to WhatsApp") }
                Spacer(Modifier.size(4.dp))
                Text(
                    "Note: WhatsApp may compress Status media. Review the result in WhatsApp before publishing.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
