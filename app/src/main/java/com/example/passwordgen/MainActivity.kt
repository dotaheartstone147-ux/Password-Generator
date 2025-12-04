package com.example.passwordgen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.passwordgen.ui.theme.PasswordGenTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PasswordGenTheme {
                // A surface container using the 'background' color from the theme
                var result by remember { mutableStateOf("") }
                var clipBoard by remember { mutableFloatStateOf(0f) }
                var passLength by remember { mutableStateOf("") }

                var incSymbol by remember { mutableStateOf(false) }
                var incNumber by remember { mutableStateOf(false) }


                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column (verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                        ){
                        Text(text = "Password Generator", fontSize = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)

                        Spacer(modifier = Modifier.height(10.dp))
                        Clippy(result,clipBoard)

                        Spacer(modifier = Modifier.height(10.dp))
                       Row (horizontalArrangement = Arrangement.SpaceEvenly,
                           verticalAlignment = Alignment.CenterVertically
                           ){
                           Text(text = "Length of password: ")
                           OutlinedTextField(value = passLength, onValueChange = {passLength = it},singleLine = true, placeholder = {Text(text = passLength)})
                       }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "Include Symbol: ")
                        Switch(
                            checked = incSymbol,

                            onCheckedChange = { incSymbol = it },

                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "Include Number: ")
                        Switch(
                            checked = incNumber,
                            onCheckedChange = { incNumber = it }
                        )

                        OutlinedButton(onClick = {
                            // Validate password length
                            if (passLength.isEmpty()) {
                                result = "Please enter a password length"

                                return@OutlinedButton
                            }

                            // Build the API URL dynamically
                            val baseUrl = "https://api.genratr.com/?length=$passLength&uppercase&lowercase"

                            val apiUrl = buildString {
                                append(baseUrl)
                                if (incSymbol) append("&special")
                                if (incNumber) append("&numbers")
                            }

                            // Launch API request
                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    val response = URL(apiUrl).readText()
                                    val password = JSONObject(response).getString("password")

                                    withContext(Dispatchers.Main) {
                                        result = password
                                        clipBoard = 1f // Show Clippy
                                    }
                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) {
                                        result = "Error: ${e.message}"
                                    }
                                }
                            }
                        }) {
                            Text(text = "Generate password")
                        }




                    }




                }
            }
        }
    }
}
@Composable
fun Clippy(result : String, show: Float){
    val clipboardManager = LocalClipboardManager.current

    Row(horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.alpha(show)
    ) {
        Text(text = result, color = Color.Green, textAlign = TextAlign.Center,modifier = Modifier.weight(1f).padding(end = 10.dp))
        OutlinedButton(onClick = {
            clipboardManager.setText(AnnotatedString(result))
        },
            modifier = Modifier.widthIn(min = 70.dp),
            colors = ButtonDefaults.buttonColors(
                Color(0xFF66BB6A)
            )
        ) {
            Text(text = "Copy", fontSize = 15.sp, color = Color.White, modifier = Modifier.padding(4.dp))
        }
    }
}
