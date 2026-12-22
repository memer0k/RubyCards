package com.example.rubycards.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rubycards.ui.theme.*
import com.example.rubycards.utils.SessionManager

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val name = SessionManager.getUserName(context).orEmpty().ifBlank { "Пользователь" }
    val email = SessionManager.getUserEmail(context).orEmpty().ifBlank { "Не указан" }

    RubyScreen {
        RubyHeader("Профиль", onBack)

        RubyCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(84.dp).clip(CircleShape).background(RubySoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.take(1).uppercase(),
                        color = RubyRed,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(name, color = RubyInk, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall)
            }
        }

        RubySectionTitle("Учётная запись")
        RubyCard {
            RubyInfoRow("Электронная почта", email)
            HorizontalDivider(color = RubyBorder)
            RubyInfoRow(
                "Сессия",
                if (SessionManager.isLoggedIn(context)) "Активна" else "Не активна"
            )
        }

        RubySectionTitle("Моё обучение")
        RubyCard {
            Row(modifier = Modifier.fillMaxWidth()) {
                StatItem("Темы", Modifier.weight(1f))
                StatItem("Карточки", Modifier.weight(1f))
                StatItem("Тесты", Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Статистика появится после подключения учёта прогресса.",
                color = RubyMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun StatItem(title: String, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("—", color = RubyRed, fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineSmall)
        Text(title, color = RubyMuted, style = MaterialTheme.typography.bodySmall)
    }
}
