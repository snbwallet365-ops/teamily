package com.visamotion.visaagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.visamotion.visaagent.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisaAgentApp(vault: Vault, onChange: (Vault) -> Unit, newId: (String) -> String) {
    var tab by remember { mutableStateOf(Tab.Chats) }
    var openChatId by remember { mutableStateOf<String?>(null) }
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun pick(next: Tab) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        tab = next
    }

    Scaffold(
        containerColor = Milk.Canvas,
        topBar = { MilkTopBar(tab) },
        bottomBar = {
            NavigationBar(containerColor = Milk.Surface, tonalElevation = 0.dp) {
                listOf(Tab.Chats, Tab.Agents, Tab.Discover, Tab.Memory, Tab.Artifacts).forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { pick(item) },
                        icon = { Icon(Icons.Filled.Menu, contentDescription = item.label) },
                        label = { Text(item.label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            SectionRow(tab) { pick(it) }
            when (tab) {
                Tab.Chats -> ChatsScreen(vault, onOpen = { openChatId = it })
                Tab.Agents -> AgentsScreen(vault)
                Tab.Teams -> TeamsScreen(vault)
                Tab.Automations -> AutomationsScreen(vault, onChange)
                Tab.Discover -> DiscoverScreen(vault)
                Tab.Memory -> MemoryScreen(vault)
                Tab.Artifacts -> ArtifactsScreen(vault)
                Tab.Studio -> StudioScreen(vault, onChange)
            }
        }
    }

    val chatId = openChatId
    if (chatId != null) {
        ModalBottomSheet(
            onDismissRequest = { openChatId = null },
            sheetState = sheetState,
            containerColor = Milk.Surface,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            ChatSheet(vault, chatId, onChange, newId)
        }
    }
}

@Composable
private fun MilkTopBar(tab: Tab) {
    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
        Text("VISA AGENT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Milk.Brown, letterSpacing = 1.4.sp)
        Spacer(Modifier.height(4.dp))
        Text(tab.label, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Milk.Ink)
        Text(subtitle(tab), fontSize = 12.5.sp, color = Milk.Dim)
    }
}

private fun subtitle(tab: Tab): String = when (tab) {
    Tab.Chats -> "Live agent conversations"
    Tab.Agents -> "Your visa specialists"
    Tab.Teams -> "Case teams"
    Tab.Automations -> "Scheduled work"
    Tab.Discover -> "Add new specialists"
    Tab.Memory -> "What your team knows"
    Tab.Artifacts -> "Saved outputs"
    Tab.Studio -> "Preview, deploy and plan"
}

@Composable
private fun SectionRow(current: Tab, onPick: (Tab) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(Tab.entries.toList()) { item ->
            val on = item == current
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (on) Milk.Ink else Milk.Surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (on) Milk.Ink else Milk.Line),
                onClick = { onPick(item) }
            ) {
                Text(
                    item.label,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (on) Color.White else Milk.Dim
                )
            }
        }
    }
}

@Composable
fun MilkCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Milk.Surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, Milk.Line),
        shadowElevation = 2.dp
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun AgentBadge(symbol: String, size: Int = 44) {
    Box(
        Modifier.size(size.dp).clip(RoundedCornerShape(14.dp)).background(Milk.Surface2),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol.take(2), fontSize = (size / 2.6).sp)
    }
}
