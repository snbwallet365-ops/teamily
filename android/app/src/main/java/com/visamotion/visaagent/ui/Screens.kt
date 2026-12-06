package com.visamotion.visaagent.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.visamotion.visaagent.data.*

@Composable
fun ChatsScreen(vault: Vault, onOpen: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(vault.chats.sortedByDescending { it.updatedAt }) { chat ->
            val agent = vault.agents.firstOrNull { it.id == chat.agentId }
            MilkCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AgentBadge(agent?.symbol ?: "V")
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(agent?.name ?: "Agent", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                        Text(chat.messages.lastOrNull()?.text ?: "No messages yet", fontSize = 12.5.sp, color = Milk.Dim, maxLines = 2)
                    }
                    if (chat.unread > 0) {
                        Surface(shape = RoundedCornerShape(999.dp), color = Milk.Ink) {
                            Text("${chat.unread}", Modifier.padding(horizontal = 8.dp, vertical = 3.dp), color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onOpen(chat.id) },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Milk.Surface2, contentColor = Milk.Ink),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Open chat", fontSize = 13.sp) }
            }
        }
    }
}

@Composable
fun ChatSheet(vault: Vault, chatId: String, onChange: (Vault) -> Unit, newId: (String) -> String) {
    val chat = vault.chats.firstOrNull { it.id == chatId } ?: return
    val agent = vault.agents.firstOrNull { it.id == chat.agentId }
    var draft by remember { mutableStateOf("") }

    Column(Modifier.fillMaxWidth().heightIn(min = 320.dp, max = 620.dp)) {
        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            AgentBadge(agent?.symbol ?: "V", 38)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(agent?.name ?: "Agent", fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                Text("online · replies instantly", fontSize = 11.5.sp, color = Milk.Dim)
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(Modifier.weight(1f).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(chat.messages) { msg ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.mine) Arrangement.End else Arrangement.Start) {
                    Surface(
                        color = if (msg.mine) Milk.Surface2 else Color.Transparent,
                        shape = RoundedCornerShape(20.dp),
                        border = if (msg.mine) androidx.compose.foundation.BorderStroke(1.dp, Milk.Line) else null
                    ) {
                        Text(msg.text, Modifier.padding(horizontal = 14.dp, vertical = 10.dp), fontSize = 14.sp, color = Milk.Ink)
                    }
                }
            }
        }
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message ${agent?.name ?: ""}") },
                shape = RoundedCornerShape(999.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Milk.Line, unfocusedBorderColor = Milk.Line,
                    focusedContainerColor = Milk.Surface, unfocusedContainerColor = Milk.Surface
                )
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    val text = draft.trim()
                    if (text.isEmpty()) return@Button
                    draft = ""
                    val mine = Message(newId("m"), true, text)
                    val reply = Message(newId("m"), false, offlineReply(agent?.name ?: "Agent", text))
                    val updated = vault.copy(chats = vault.chats.map {
                        if (it.id == chat.id) it.copy(messages = it.messages + mine + reply, updatedAt = System.currentTimeMillis()) else it
                    })
                    onChange(updated)
                },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Milk.Ink, contentColor = Color.White)
            ) { Text("Send") }
        }
    }
}

fun offlineReply(agent: String, text: String): String {
    val t = text.lowercase()
    return when {
        "checklist" in t || "document" in t -> "Standard file: passport 6+ months, photos on white, ticket, hotel booking, bank statement, cover letter. I saved the checklist to Artifacts."
        "appointment" in t || "slot" in t -> "I will watch VFS slots today and ping you the first open block for two applicants."
        "bank" in t -> "Three to six months statement, stamped, with a balance that matches the trip length."
        "letter" in t -> "I can draft the cover letter and the sponsor letter. Tell me the travel dates and who pays."
        else -> "$agent here. Tell me the destination and applicant type and I will build the exact file list."
    }
}

@Composable
fun AgentsScreen(vault: Vault) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(vault.agents) { agent ->
            MilkCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AgentBadge(agent.symbol)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(agent.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                        Text(agent.role, fontSize = 12.sp, color = Milk.Dim)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(agent.summary, fontSize = 12.8.sp, color = Milk.Dim)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    agent.skills.forEach { skill ->
                        Surface(shape = RoundedCornerShape(999.dp), color = Milk.Surface2) {
                            Text(skill, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), fontSize = 11.sp, color = Milk.Dim)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeamsScreen(vault: Vault) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(vault.teams) { team ->
            MilkCard {
                Text(team.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                Text(team.summary, fontSize = 12.5.sp, color = Milk.Dim)
                Spacer(Modifier.height(8.dp))
                Text("${team.memberIds.size} agents", fontSize = 11.5.sp, color = Milk.Brown)
            }
        }
    }
}

@Composable
fun AutomationsScreen(vault: Vault, onChange: (Vault) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(vault.automations) { item ->
            MilkCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                        Text(item.schedule, fontSize = 12.sp, color = Milk.Dim)
                    }
                    Switch(
                        checked = item.on,
                        onCheckedChange = { value ->
                            onChange(vault.copy(automations = vault.automations.map { if (it.id == item.id) it.copy(on = value) else it }))
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = Milk.Green, uncheckedTrackColor = Milk.Surface2)
                    )
                }
            }
        }
    }
}

@Composable
fun DiscoverScreen(vault: Vault) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(listOf("Türkiye e-Visa", "Malaysia eVISA", "Japan itinerary", "Translation and attestation")) { name ->
            MilkCard {
                Text(name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                Text("Add this specialist to your team", fontSize = 12.sp, color = Milk.Dim)
            }
        }
    }
}

@Composable
fun MemoryScreen(vault: Vault) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(vault.memories) { memo ->
            MilkCard {
                Text(memo.key, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Milk.Brown)
                Text(memo.value, fontSize = 13.5.sp, color = Milk.Ink)
            }
        }
    }
}

@Composable
fun ArtifactsScreen(vault: Vault) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(vault.artifacts) { art ->
            MilkCard {
                Text(art.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink)
                Text(art.body, fontSize = 12.5.sp, color = Milk.Dim)
            }
        }
    }
}
