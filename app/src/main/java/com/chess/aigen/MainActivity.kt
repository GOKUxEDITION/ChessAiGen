package com.chess.aigen

import com.sm.games.ChessActivity
import com.sm.games.ChessDifficultyActivity

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Felt = Color(0xFF173D32)
private val Gold = Color(0xFFD9AE59)
private val Page = Color(0xFFF4F1E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Felt, secondary = Gold, background = Page, surface = Color.White
            )) {
                ChessAiGenHome(
                    onPlayAi = { startActivity(Intent(this, ChessDifficultyActivity::class.java)) },
                    onLocal = {
                        startActivity(Intent(this, ChessActivity::class.java).putExtra("vsComputer", false))
                    }
                )
            }
        }
    }
}

@Composable
private fun ChessAiGenHome(onPlayAi: () -> Unit, onLocal: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Page) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("ChessAiGen", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, color = Felt)
                Text("Think ahead. Play smarter.", color = Color(0xFF52635C))
            }
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Felt)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("♟  YOUR NEXT MOVE STARTS HERE", color = Gold, style = MaterialTheme.typography.labelLarge)
                    Text("A classic game, with room to grow.", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Play against the existing chess AI or challenge another person on this device.", color = Color.White.copy(alpha = .82f))
                }
            }
            Text("PLAY", style = MaterialTheme.typography.labelLarge, color = Felt, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionCard("Play vs AI", "Choose Easy, Medium or Hard", Modifier.weight(1f), onPlayAi)
                ActionCard("Local 2 Player", "Take turns on one device", Modifier.weight(1f), onLocal)
            }
            Text("UPGRADE ROADMAP", style = MaterialTheme.typography.labelLarge, color = Felt, fontWeight = FontWeight.Bold)
            val planned = listOf(
                "Online multiplayer" to "Firebase setup required",
                "Chess clock" to "In development",
                "Game history & PGN" to "In development",
                "Ratings & leaderboard" to "Backend required",
                "Puzzles & daily challenges" to "Planned"
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                planned.forEach { (title, status) ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(title, color = Felt, fontWeight = FontWeight.SemiBold)
                            Text(status, color = Color(0xFF68766F), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Text("Original chess engine and classic screens are retained in this upgrade build.", color = Color(0xFF68766F), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ActionCard(title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.heightIn(min = 124.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text("♞", color = Gold, style = MaterialTheme.typography.headlineMedium)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Felt, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color(0xFF68766F), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
