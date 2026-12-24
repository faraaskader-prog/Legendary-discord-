package com.packforge.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.packforge.app.core.PackManager
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val packManager = PackManager(this)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var status by remember { mutableStateOf("Ready") }
                    var lastPack by remember { mutableStateOf<File?>(null) }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("PackForge", style = MaterialTheme.typography.headlineMedium)
                        Text(status)

                        Button(onClick = {
                            val pack = packManager.createNewPack(
                                name = "My Cool Pack",
                                description = "Created with PackForge",
                                isResourcePack = true
                            )
                            lastPack = pack
                            status = "Created: ${pack.name}"
                            Toast.makeText(this@MainActivity, "Pack created!", Toast.LENGTH_SHORT).show()
                        }) {
                            Text("Create New Resource Pack")
                        }

                        Button(onClick = {
                            lastPack?.let { pack ->
                                val exported = packManager.exportAsMcpack(pack)
                                status = "Exported!\n${exported.absolutePath}"
                                Toast.makeText(this@MainActivity, "Exported as .mcpack", Toast.LENGTH_LONG).show()
                            } ?: run {
                                status = "Create a pack first"
                            }
                        }) {
                            Text("Export as .mcpack")
                        }
                    }
                }
            }
        }
    }
}
