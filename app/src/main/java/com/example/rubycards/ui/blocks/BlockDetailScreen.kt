package com.example.rubycards.ui.blocks

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rubycards.ui.blocks.content.IntroToRubyContent
import com.example.rubycards.ui.theme.*

@Composable
fun BlockDetailScreen(
    blockName: String,
    onBack: () -> Unit
) {
    var isFavorite by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Теория, 1 = Практика
    val context = LocalContext.current

    // Создаём ScrollState для управления скроллом
    val scrollState = rememberScrollState()

    // Ключ для сохранения позиции (уникальный для каждого блока)
    val scrollKey = "scroll_position_$blockName"

    // Восстанавливаем позицию при первом запуске
    LaunchedEffect(blockName) {
        val savedPosition = context.getSharedPreferences("ruby_cards_prefs", Context.MODE_PRIVATE)
            .getInt(scrollKey, 0)
        scrollState.scrollTo(savedPosition)
    }

    // Сохраняем позицию при изменении
    LaunchedEffect(scrollState.value) {
        context.getSharedPreferences("ruby_cards_prefs", Context.MODE_PRIVATE)
            .edit()
            .putInt(scrollKey, scrollState.value)
            .apply()
    }

    val tabs = listOf("Теория", "Практика")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RubyBackground)
            .safeDrawingPadding()
    ) {
        // --- HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable { onBack() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = RubyRed
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Назад",
                    color = RubyRed,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            IconButton(onClick = { isFavorite = !isFavorite }) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "В избранное",
                    tint = if (isFavorite) Color(0xFFFFC107) else RubyRed,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // --- НАЗВАНИЕ БЛОКА ---
        Text(
            text = blockName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = RubyRed,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // --- ВКЛАДКИ ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(RubySoft),
            horizontalArrangement = Arrangement.Center
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = selectedTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) RubyRed else Color.Transparent)
                        .clickable { selectedTab = index }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = if (isSelected) Color.White else Color.Gray,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- КОНТЕНТ ---
        when (selectedTab) {
            0 -> if (blockName == "Введение в Ruby" || blockName == "Введение в руби") {
                IntroToRubyContent(scrollState)
            } else {
                TheoryPlaceholder()
            }
            1 -> PracticeContent()
        }
    }
}

@Composable
private fun PracticeContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🔒 Практика",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Практика будет доступна после изучения теории",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}
@Composable
private fun TheoryPlaceholder() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Теория готовится", color = RubyInk,
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("Материал для этого раздела появится позже.", color = RubyMuted,
            textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
    }
}
