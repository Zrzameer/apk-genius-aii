package com.apkgenius.ai

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GeniusHome()
        }
    }
}

@Composable
fun GeniusHome() {
    var prompt by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val accent = Color(0xFF42D9FF)
    val background = Color(0xFF0B1020)
    val handler = remember { Handler(Looper.getMainLooper()) }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(35.dp))

            Text(
                text = "APK GENIUS AI",
                color = accent,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Your Ideas. Our Intelligence.",
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "What do you want to create?",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Describe your app in Hindi or English...")
                },
                minLines = 4,
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    if (prompt.isBlank()) {
                        error = "Pehle apna app idea likho."
                    } else {
                        loading = true
                        answer = ""
                        error = ""

                        Thread {
                            var connection: HttpURLConnection? = null

                            try {
                                val url = URL(
                                    "https://apk-genius-ai-backend.zameerzr3.workers.dev"
                                )

                                connection =
                                    (url.openConnection() as HttpURLConnection).apply {
                                        requestMethod = "POST"
                                        connectTimeout = 20000
                                        readTimeout = 60000
                                        doOutput = true
                                        setRequestProperty(
                                            "Content-Type",
                                            "application/json"
                                        )
                                    }

                                val request = JSONObject().apply {
                                    put("prompt", prompt)
                                }

                                connection.outputStream.use {
                                    it.write(request.toString().toByteArray(Charsets.UTF_8))
                                }

                                val status = connection.responseCode

                                val stream = if (status in 200..299) {
                                    connection.inputStream
                                } else {
                                    connection.errorStream
                                }

                                val responseText = stream.bufferedReader().use {
                                    it.readText()
                                }

                                val json = JSONObject(responseText)

                                if (status in 200..299) {
                                    val result = json.optString("answer")

                                    if (result.isNotBlank()) {
                                        handler.post {
                                            answer = result
                                            loading = false
                                        }
                                    } else {
                                        throw Exception("AI returned an empty response")
                                    }
                                } else {
                                    throw Exception(
                                        json.optString(
                                            "error",
                                            "Server error: $status"
                                        )
                                    )
                                }

                            } catch (e: Exception) {
                                handler.post {
                                    error = e.message ?: "Something went wrong."
                                    loading = false
                                }
                            } finally {
                                connection?.disconnect()
                            }
                        }.start()
                    }
                },
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent
                )
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.Black,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        "Generate My App",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (error.isNotEmpty()) {
                Text(
                    text = error,
                    color = Color(0xFFFF7777),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (answer.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF18243A)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "AI RESPONSE",
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = answer,
                            color = Color.White,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(35.dp))

            Text(
                text = "CREATE WITHOUT LIMITS",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}
