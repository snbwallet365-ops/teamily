package com.visamotion.visaagent.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "visa_agent")

class Store(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val vaultKey = stringPreferencesKey("vault")

    val vault: Flow<Vault> = context.dataStore.data.map { prefs ->
        val raw = prefs[vaultKey]
        if (raw.isNullOrBlank()) seed()
        else runCatching { json.decodeFromString<Vault>(raw) }.getOrElse { seed() }
    }

    suspend fun save(vault: Vault) {
        context.dataStore.edit { it[vaultKey] = json.encodeToString(Vault.serializer(), vault) }
    }

    fun newId(prefix: String) = prefix + "-" + UUID.randomUUID().toString().take(8)

    companion object {
        fun seed(): Vault {
            val now = System.currentTimeMillis()
            val agents = listOf(
                Agent("a1", "Gulf Visa Specialist", "moon.stars.fill", "Saudi, UAE, Qatar files", "Checklists, sponsor letters and appointment slots for Gulf visit visas.", listOf("Saudi", "UAE", "Checklist"), 0),
                Agent("a2", "Schengen Specialist", "globe.europe.africa.fill", "Europe 29 countries", "Covers appointment booking, insurance and itinerary proofs for Schengen.", listOf("Schengen", "Insurance"), 1),
                Agent("a3", "UK & Ireland Advisor", "crown.fill", "Standard visitor", "Bank statements, sponsor documents and cover letters for UK visitor visas.", listOf("UK", "Documents"), 2),
                Agent("a4", "US & Canada Advisor", "shield.lefthalf.filled", "B1/B2, visitor", "DS-160 guidance, interview prep and supporting document order.", listOf("DS-160", "Interview"), 3),
                Agent("a5", "Australia & NZ Advisor", "airplane", "Visitor 600", "ImmiAccount steps, health declaration and funds evidence.", listOf("ImmiAccount", "Funds"), 4),
                Agent("a6", "Document Checklist Agent", "checklist", "Lists and audits", "Builds a per-country document checklist and audits what is missing.", listOf("Checklist", "Audit"), 5),
                Agent("a7", "Cover Letter Writer", "square.and.pencil", "Letters and affidavits", "Writes sponsor letters, cover letters and affidavits in clean English.", listOf("Letters", "Affidavit"), 0),
                Agent("a8", "Appointment Agent", "calendar", "Slots and biometrics", "Tracks VFS and embassy slots and prepares the biometrics file.", listOf("VFS", "Biometrics"), 1),
                Agent("a9", "Interview Coach", "mic.fill", "Mock interviews", "Runs mock visa interviews with likely questions and answers.", listOf("Mock", "Practice"), 2),
                Agent("a10", "Compliance Reviewer", "checkmark.shield.fill", "Risk review", "Flags weak documents, inconsistencies and refusal risks before filing.", listOf("Risk", "Review"), 3)
            )
            val chats = listOf(
                Chat("c1", "a1", 2, now - 180000, listOf(
                    Message("m1", false, "Saudi visit visa checklist ready. Want the file?", now - 540000),
                    Message("m2", true, "Yes, send it.", now - 360000),
                    Message("m3", false, "Passport 6+ months, white background photos, return ticket, hotel booking, 3 to 6 months bank statement and a cover letter. Saved to Artifacts.", now - 180000)
                )),
                Chat("c2", "a6", 0, now - 3600000, listOf(
                    Message("m4", false, "Uploaded 9 documents, 2 are missing: sponsor NID copy and bank solvency.", now - 3600000)
                )),
                Chat("c3", "a7", 0, now - 72000000, listOf(
                    Message("m5", false, "Draft cover letter for a family visit is ready to review.", now - 72000000)
                ))
            )
            val teams = listOf(
                Team("t1", "Saudi Umrah Case Team", "moon.stars.fill", "Applicant, sponsor and travel documents in one place.", listOf("a1", "a6", "a8")),
                Team("t2", "Schengen Family Trip", "globe.europe.africa.fill", "Four applicants, one appointment block.", listOf("a2", "a6", "a9")),
                Team("t3", "Client Onboarding", "users", "Intake, letter and compliance in one flow.", listOf("a1", "a7", "a10"))
            )
            val automations = listOf(
                Automation("au1", "Morning slot check", "Daily 09:00", "Check VFS Saudi slots and report anything new.", "a8", true),
                Automation("au2", "Document expiry watch", "Weekly Mon", "Flag passports expiring within 6 months.", "a6", true),
                Automation("au3", "Weekly case digest", "Friday 18:00", "Summarise open cases and pending documents.", "a10", false)
            )
            val memories = listOf(
                MemoryItem("me1", "Applicant", "Family of four, Dhaka, first Schengen application."),
                MemoryItem("me2", "Passport", "All passports valid until 2029."),
                MemoryItem("me3", "Sponsor", "Brother in Italy, bank statement attached."),
                MemoryItem("me4", "Preference", "Bangla explanation with English documents.")
            )
            val artifacts = listOf(
                Artifact("ar1", "doc.text.fill", "Saudi visit visa checklist", "Passport, photos, ticket, hotel, bank statement, cover letter."),
                Artifact("ar2", "square.and.pencil", "Cover letter draft", "To the Consular Section, subject: family visit, 12 days."),
                Artifact("ar3", "checklist", "Schengen document audit", "Missing: insurance certificate and itinerary proof.")
            )
            return Vault(agents, chats, teams, automations, memories, artifacts, Settings())
        }
    }
}
