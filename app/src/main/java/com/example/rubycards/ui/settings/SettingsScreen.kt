package com.example.rubycards.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rubycards.ui.theme.*

@Composable
fun SettingsScreen(onBack: () -> Unit, onLogout: () -> Unit) {
    RubyScreen {
        RubyHeader("Настройки", onBack)

        RubySectionTitle("Приложение")
        RubyCard {
            RubyInfoRow("Язык интерфейса", "Русский")
            HorizontalDivider(color = RubyBorder)
            RubyInfoRow("Оформление", "Светлое")
        }

        RubySectionTitle("Обучение")
        RubyCard {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Напоминания", color = RubyInk, fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyLarge)
                    Text("В разработке", color = RubyMuted,
                        style = MaterialTheme.typography.bodySmall)
                }
                // Заглушка для будущей системы уведомлений.
                Switch(checked = false, onCheckedChange = null, enabled = false)
            }
            HorizontalDivider(color = RubyBorder)
            RubyInfoRow("Ежедневная цель", "В разработке")
        }

        RubySectionTitle("О приложении")
        RubyCard {
            RubyInfoRow("Название", "RubyCards")
            HorizontalDivider(color = RubyBorder)
            RubyInfoRow("Версия", "1.0")
        }

        RubyButton(text = "Выйти из аккаунта", onClick = onLogout)
    }
}
