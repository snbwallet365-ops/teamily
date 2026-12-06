package com.visamotion.visaagent.data

import kotlinx.serialization.Serializable

@Serializable
data class Agent(
    val id: String,
    val name: String,
    val symbol: String,
    val role: String,
    val summary: String,
    val skills: List<String> = emptyList(),
    val tint: Int = 0
)

@Serializable
data class Message(
    val id: String,
    val mine: Boolean,
    val text: String,
    val at: Long = System.currentTimeMillis()
)

@Serializable
data class Chat(
    val id: String,
    val agentId: String,
    val unread: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
    val messages: List<Message> = emptyList()
)

@Serializable
data class Team(
    val id: String,
    val name: String,
    val symbol: String,
    val summary: String,
    val memberIds: List<String> = emptyList()
)

@Serializable
data class Automation(
    val id: String,
    val name: String,
    val schedule: String,
    val prompt: String,
    val agentId: String,
    val on: Boolean = true
)

@Serializable
data class MemoryItem(val id: String, val key: String, val value: String)

@Serializable
data class Artifact(val id: String, val symbol: String, val title: String, val body: String, val at: Long = System.currentTimeMillis())

@Serializable
data class Settings(
    val provider: String = "coarena",
    val apiKey: String = "",
    val model: String = "grok-4-7",
    val ghToken: String = "",
    val ghRepo: String = "",
    val vercelToken: String = "",
    val vercelProject: String = ""
)

@Serializable
data class Vault(
    val agents: List<Agent> = emptyList(),
    val chats: List<Chat> = emptyList(),
    val teams: List<Team> = emptyList(),
    val automations: List<Automation> = emptyList(),
    val memories: List<MemoryItem> = emptyList(),
    val artifacts: List<Artifact> = emptyList(),
    val settings: Settings = Settings()
)

enum class Tab(val label: String, val symbol: String) {
    Chats("Chats", "chat"),
    Agents("Agents", "robot"),
    Teams("Teams", "users"),
    Automations("Automations", "bolt"),
    Discover("Discover", "compass"),
    Memory("Memory", "brain"),
    Artifacts("Artifacts", "layers"),
    Studio("Studio", "terminal")
}
