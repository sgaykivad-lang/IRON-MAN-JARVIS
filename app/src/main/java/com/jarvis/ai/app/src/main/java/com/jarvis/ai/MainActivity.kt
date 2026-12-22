
package com.jarvis.ai

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) {
            if (it == TextToSpeech.SUCCESS) {
                tts?.language = Locale("hi", "IN")
            }
        }

        setContent {
            var message by remember {
                mutableStateOf("नमस्ते सर! मैं आपका Jarvis हूँ।")
            }
            var status by remember {
                mutableStateOf("JARVIS ONLINE")
            }

            val speechIntent = remember {
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE,
                        "hi-IN"
                    )
                    putExtra(
                        RecognizerIntent.EXTRA_PROMPT,
                        "बोलिए सर..."
                    )
                }
            }

            val speechLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == RESULT_OK) {
                        val words = result.data
                            ?.getStringArrayListExtra(
                                RecognizerIntent.EXTRA_RESULTS
                            )

                        if (!words.isNullOrEmpty()) {
                            message = words[0]
                            status = "VOICE RECEIVED"

                            val reply = "जी सर, आपने कहा ${words[0]}"
                            tts?.speak(
                                reply,
                                TextToSpeech.QUEUE_FLUSH,
                                null,
                                "jarvis_reply"
                            )
                        }
                    } else {
                        status = "फिर से कोशिश करें"
                    }
                }

            val permissionLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { granted ->
                    if (granted) {
                        speechLauncher.launch(speechIntent)
                    } else {
                        status = "माइक्रोफोन की अनुमति जरूरी है"
                    }
                }

            MaterialTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF050B16))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "IRON MAN",
                        color = Color.Cyan,
                        fontSize = 22.sp
                    )

                    Text(
                        "J.A.R.V.I.S.",
                        color = Color.White,
                        fontSize = 36.sp
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        status,
                        color = Color(0xFF00E5FF)
                    )

                    Spacer(Modifier.height(35.dp))

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF103B65),
                        modifier = Modifier.size(180.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "J",
                                color = Color.Cyan,
                                fontSize = 100.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(35.dp))

                    Text(
                        message,
                        color = Color.White,
                        fontSize = 18.sp
                    )

                    Spacer(Modifier.height(30.dp))

                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                Manifest.permission.RECORD_AUDIO
                            )
                        },
                        shape = RoundedCornerShape(30.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0077CC)
                        )
                    ) {
                        Text("🎙 बोलिए Jarvis", fontSize = 20.sp)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}
