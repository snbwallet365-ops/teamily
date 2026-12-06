package com.visamotion.visaagent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.visamotion.visaagent.data.Store
import com.visamotion.visaagent.data.Vault
import com.visamotion.visaagent.ui.VisaAgentApp
import com.visamotion.visaagent.ui.VisaAgentTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = Store(applicationContext)
        setContent {
            VisaAgentTheme {
                val vault by store.vault.collectAsState(initial = Vault())
                VisaAgentApp(vault = vault, onChange = { updated ->
                    lifecycleScope.launch { store.save(updated) }
                }, newId = { prefix -> store.newId(prefix) })
            }
        }
    }
}
