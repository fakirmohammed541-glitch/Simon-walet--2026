package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { MyApplicationTheme { SimonGreenQuest() } }
  }
}

private data class Spot(val x: Int, val y: Int)

@Composable
private fun SimonGreenQuest() {
  var player by remember { mutableStateOf(Spot(0, 0)) }
  var coins by remember { mutableIntStateOf(0) }
  var hasKey by remember { mutableStateOf(false) }
  var won by remember { mutableStateOf(false) }
  var level by remember { mutableIntStateOf(1) }
  val coinSpots = remember(level) {
    listOf(Spot(1, 0), Spot(3, 1), Spot(1, 2), Spot(3, 3))
  }
  val keySpot = Spot(0, 4)
  val walletSpot = Spot(4, 4)
  val walls = setOf(Spot(2, 1), Spot(2, 2), Spot(2, 3), Spot(4, 1))

  fun move(dx: Int, dy: Int) {
    if (won) return
    val next = Spot((player.x + dx).coerceIn(0, 4), (player.y + dy).coerceIn(0, 4))
    if (next in walls) return
    player = next
    if (next in coinSpots) coins += 1
    if (next == keySpot) hasKey = true
    if (next == walletSpot && hasKey) won = true
  }

  Surface(Modifier.fillMaxSize(), color = Color(0xFFF1F8F1)) {
    Column(
      Modifier.fillMaxSize().padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text("SIMON", color = Color(0xFF168447), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
      Text("GREEN QUEST", color = Color(0xFF124D31), fontSize = 29.sp, fontWeight = FontWeight.Black)
      Text("لقّى المحفظة الضايعة!", color = Color(0xFF47745A), fontSize = 16.sp)
      Spacer(Modifier.height(14.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        Stat("المرحلة", level.toString())
        Stat("النقود", "🪙 $coins")
        Stat("المفتاح", if (hasKey) "🔑 معاك" else "❌")
      }
      Spacer(Modifier.height(16.dp))
      Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFDCEFE0)), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
          for (y in 0..4) {
            Row {
              for (x in 0..4) {
                val spot = Spot(x, y)
                val symbol = when {
                  spot == player -> "🧑"
                  spot == walletSpot -> "👛"
                  spot == keySpot && !hasKey -> "🔑"
                  spot in coinSpots -> "🪙"
                  spot in walls -> "🌳"
                  else -> "🌿"
                }
                Box(
                  Modifier.padding(3.dp).size(55.dp).background(
                    if (spot == player) Color(0xFFB8E3C4) else Color(0xFFF7FFF8),
                    RoundedCornerShape(12.dp)
                  ),
                  contentAlignment = Alignment.Center
                ) { Text(symbol, fontSize = 25.sp) }
              }
            }
          }
        }
      }
      Spacer(Modifier.height(12.dp))
      Text(
        if (won) "🎉 برافو! لقيتي المحفظة!" else if (!hasKey) "جمع المفتاح 🔑 ومن بعد سير للمحفظة 👛" else "المفتاح معاك! وصل للمحفظة 👛",
        color = Color(0xFF17683D), fontWeight = FontWeight.Bold, fontSize = 15.sp
      )
      Spacer(Modifier.height(10.dp))
      Text("حرّك الشخصية بالأسهم", color = Color(0xFF66816E), fontSize = 13.sp)
      MoveButton("▲") { move(0, -1) }
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        MoveButton("◀") { move(-1, 0) }
        MoveButton("▼") { move(0, 1) }
        MoveButton("▶") { move(1, 0) }
      }
      Spacer(Modifier.weight(1f))
      if (won) {
        Button(
          onClick = {
            level += 1
            player = Spot(0, 0)
            hasKey = false
            won = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF168447)),
          modifier = Modifier.fillMaxWidth()
        ) { Text("المرحلة التالية") }
      } else {
        Text("تجنّب الأشجار 🌳 واجمع النقود في الطريق", color = Color(0xFF789080), fontSize = 12.sp)
      }
    }
  }
}

@Composable
private fun Stat(label: String, value: String) {
  Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
    Column(Modifier.padding(horizontal = 13.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Text(label, color = Color(0xFF66816E), fontSize = 11.sp)
      Text(value, color = Color(0xFF17683D), fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
  }
}

@Composable
private fun MoveButton(label: String, onClick: () -> Unit) {
  Button(
    onClick = onClick,
    modifier = Modifier.size(width = 66.dp, height = 48.dp),
    contentPadding = PaddingValues(0.dp),
    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF168447)),
    shape = RoundedCornerShape(14.dp)
  ) { Text(label, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
}
