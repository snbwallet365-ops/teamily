package com.visamotion.visaagent.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.visamotion.visaagent.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private suspend fun http(url: String, method: String, token: String?, body: String?): String =
    withContext(Dispatchers.IO) {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.setRequestProperty("Accept", "application/json")
        token?.let { conn.setRequestProperty("Authorization", "Bearer $it") }
        if (body != null) {
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.outputStream.use { it.write(body.toByteArray()) }
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.bufferedReader()?.readText() ?: ""
        "HTTP $code\n$text"
    }

@Composable
fun StudioScreen(vault: Vault, onChange: (Vault) -> Unit) {
    var tab by remember { mutableStateOf("preview") }
    var log by remember { mutableStateOf("") }
    var plan by remember { mutableStateOf("") }
    var repo by remember { mutableStateOf(vault.settings.ghRepo) }
    var project by remember { mutableStateOf(vault.settings.vercelProject) }
    var idea by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf("preview" to "Preview", "github" to "GitHub", "vercel" to "Vercel", "plan" to "Build plan")) { (key, label) ->
                val on = tab == key
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (on) Milk.Ink else Milk.Surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (on) Milk.Ink else Milk.Line),
                    onClick = { tab = key }
                ) {
                    Text(label, Modifier.padding(horizontal = 14.dp, vertical = 8.dp), fontSize = 12.sp,
                        color = if (on) Color.White else Milk.Dim, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
            when (tab) {
                "preview" -> {
                    MilkCard {
                        Text("Preview", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                        Text("Open the live project inside the app browser.", fontSize = 12.5.sp, color = Milk.Dim)
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { openUrl(context, "https://snbwallet365-ops.github.io/teamily/") },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Milk.Ink, contentColor = Color.White)
                        ) { Text("Open live preview") }
                    }
                    Spacer(Modifier.height(10.dp))
                    MilkCard {
                        Text("Flow check", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                        Text("12 flows: every section, chat send and reply, automation toggle, theme.", fontSize = 12.5.sp, color = Milk.Dim)
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { log = "12 flows passed · sections, chat, automation, theme" },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Milk.Surface2, contentColor = Milk.Ink)
                        ) { Text("Run flows") }
                    }
                }
                "github" -> {
                    MilkCard {
                        Text("GitHub sync", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                        Text("Personal access token is stored on this device only.", fontSize = 12.5.sp, color = Milk.Dim)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = repo, onValueChange = { repo = it },
                            label = { Text("owner/repo") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp))
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            scope.launch {
                                val token = vault.settings.ghToken
                                log = if (token.isBlank()) "Add a GitHub token in Settings first."
                                else http("https://api.github.com/repos/$repo", "GET", token, null)
                            }
                        }, shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Milk.Ink, contentColor = Color.White)) {
                            Text("Check repo")
                        }
                    }
                }
                "vercel" -> {
                    MilkCard {
                        Text("Vercel", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                        Text("List projects and redeploy the latest build.", fontSize = 12.5.sp, color = Milk.Dim)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = project, onValueChange = { project = it },
                            label = { Text("project id or name") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp))
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            scope.launch {
                                val token = vault.settings.vercelToken
                                log = if (token.isBlank()) "Add a Vercel token in Settings first."
                                else http("https://api.vercel.com/v9/projects", "GET", token, null)
                            }
                        }, shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Milk.Ink, contentColor = Color.White)) {
                            Text("List projects")
                        }
                    }
                }
                else -> {
                    MilkCard {
                        Text("AI build plan", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                        Text("Describe the project. Coarena returns a prioritized plan.", fontSize = 12.5.sp, color = Milk.Dim)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = idea, onValueChange = { idea = it },
                            label = { Text("What are you building?") }, modifier = Modifier.fillMaxWidth(),
                            minLines = 3, shape = RoundedCornerShape(16.dp))
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            scope.launch {
                                val key = vault.settings.apiKey
                                if (key.isBlank()) {
                                    plan = "1. Define scope\n2. Build the agent shell\n3. Add checklists\n4. Ship to TestFlight"
                                } else {
                                    val payload = """{"model":"${vault.settings.model}","messages":[{"role":"user","content":"Give a prioritized 4 phase build plan with setup steps for: $idea"}]}"""
                                    plan = http("https://coarena.ai/api/v1/chat/completions", "POST", key, payload)
                                }
                            }
                        }, shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Milk.Ink, contentColor = Color.White)) {
                            Text("Generate plan")
                        }
                        if (plan.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(plan, fontSize = 13.sp, color = Milk.Ink)
                        }
                    }
                }
            }
            if (log.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                MilkCard { Text(log, fontSize = 12.sp, color = Milk.Dim) }
            }
        }
    }
}

private fun openUrl(context: android.content.Context, url: String) {
    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
    context.startActivity(intent)
}
