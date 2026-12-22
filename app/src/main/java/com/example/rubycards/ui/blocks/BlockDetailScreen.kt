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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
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
import com.example.rubycards.ui.blocks.content.PracticeContent
import com.example.rubycards.ui.theme.*

@Composable
fun BlockDetailScreen(
    blockName: String,
    onBack: () -> Unit
) {
    var isFavorite by remember { mutableStateOf(false) }

    var selectedTab by rememberSaveable(blockName) {
        mutableStateOf(if (blockName == "Практика") 1 else 0)
    }

    val practiceStateHolder = rememberSaveableStateHolder()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val scrollKey = "scroll_position_$blockName"

    LaunchedEffect(blockName) {
        val savedPosition = context
            .getSharedPreferences(
                "ruby_cards_prefs",
                Context.MODE_PRIVATE
            )
            .getInt(scrollKey, 0)

        scrollState.scrollTo(savedPosition)
    }

    LaunchedEffect(scrollState.value) {
        context
            .getSharedPreferences(
                "ruby_cards_prefs",
                Context.MODE_PRIVATE
            )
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

            IconButton(
                onClick = { isFavorite = !isFavorite }
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "В избранное",
                    tint = if (isFavorite) {
                        Color(0xFFFFC107)
                    } else {
                        RubyRed
                    },
                    modifier = Modifier.size(32.dp)
                )
            }
        }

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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(RubySoft)
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = selectedTab == index

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isSelected) RubyRed
                            else Color.Transparent
                        )
                        .clickable { selectedTab = index }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = if (isSelected) {
                            Color.White
                        } else {
                            RubyMuted
                        },
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> {
                if (
                    blockName == "Введение в Ruby" ||
                    blockName == "Введение в руби"
                ) {
                    IntroToRubyContent(scrollState)
                } else {
                    TheoryPlaceholder()
                }
            }

            1 -> {
                practiceStateHolder.SaveableStateProvider(
                    "practice_$blockName"
                ) {
                    PracticeContent(blockName)
                }
            }
        }
    }
}

@Composable
private fun TheoryPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Теория готовится",
            color = RubyInk,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Материал для этого раздела появится позже.",
            color = RubyMuted,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}