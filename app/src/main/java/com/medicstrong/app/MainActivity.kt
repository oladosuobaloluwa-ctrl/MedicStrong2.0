package com.medicstrong.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private enum class Destination(val label: String) {
    HOME("Home"), ATLAS("Atlas"), TUTOR("Socratic AI"), STUDY("Study")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MedicStrongApp() }
    }
}

@Composable
private fun MedicStrongApp() {
    var selected by remember { mutableStateOf(Destination.HOME) }
    val navy = Color(0xFF102A56)
    MaterialTheme {
        Surface(color = Color(0xFFF5F7FB), modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Color(0xFFF5F7FB),
                bottomBar = {
                    NavigationBar {
                        Destination.entries.forEach { destination ->
                            val icon = when (destination) {
                                Destination.HOME -> Icons.Default.Home
                                Destination.ATLAS -> Icons.Default.ViewInAr
                                Destination.TUTOR -> Icons.Default.AutoAwesome
                                Destination.STUDY -> Icons.Default.Book
                            }
                            NavigationBarItem(
                                selected = selected == destination,
                                onClick = { selected = destination },
                                icon = { Icon(icon, contentDescription = destination.label) },
                                label = { Text(destination.label) }
                            )
                        }
                    }
                }
            ) { padding ->
                when (selected) {
                    Destination.HOME -> HomeScreen(navy, padding)
                    Destination.ATLAS -> FeatureScreen("3D Anatomy Atlas", "The atlas module will use an embedded 3D model viewer. No external iframe.", padding)
                    Destination.TUTOR -> FeatureScreen("Socratic AI", "The assistant will be connected through a protected backend endpoint. AI is not connected yet.", padding)
                    Destination.STUDY -> FeatureScreen("Study centre", "Notes, topic lists, question practice and CBT mode are being added.", padding)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(navy: Color, padding: PaddingValues) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("MEDICSTRONG", color = navy, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Text("Learn medicine with confidence.", style = MaterialTheme.typography.headlineMedium, color = navy)
            Text("Your medical learning workspace.", color = Color(0xFF5E6878))
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = navy)) {
                Column(Modifier.padding(20.dp)) {
                    Text("Your next level starts here", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("Anatomy • Physiology • Medical Biochemistry", color = Color.White)
                }
            }
        }
        item {
            Text("Learning tools", style = MaterialTheme.typography.titleLarge, color = navy)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureCard("3D Anatomy Atlas", "Explore anatomical structures in 3D")
                FeatureCard("Socratic AI", "Understand concepts through guided questions")
                FeatureCard("Study centre", "Notes, questions and CBT practice")
            }
        }
    }
}

@Composable
private fun FeatureScreen(title: String, description: String, padding: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF102A56))
        Text(description, color = Color(0xFF5E6878))
        Text("Foundation screen — feature implementation is still in progress.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun FeatureCard(title: String, description: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color(0xFF102A56))
                Text(description, color = Color(0xFF5E6878), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
