package com.example.rubycards.ui.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rubycards.network.LeaderboardData
import com.example.rubycards.network.LeaderboardEvent
import com.example.rubycards.network.LeaderboardSocket
import com.example.rubycards.network.LeaderboardUser
import com.example.rubycards.ui.theme.*
import com.example.rubycards.utils.SessionManager

@Composable
fun LeaderboardScreen(onBack: () -> Unit) {

    val context = LocalContext.current
    val token = SessionManager.getAuthToken(context)

    var leaderboard by remember {
        mutableStateOf<LeaderboardData?>(null)
    }

    var connected by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var reload by remember {
        mutableStateOf(0)
    }

    LaunchedEffect(token, reload) {

        connected = false
        error = null

        if (token.isNullOrBlank()) {

            error = "Необходима авторизация"

        } else {

            LeaderboardSocket.observe(token).collect { event ->

                when (event) {

                    is LeaderboardEvent.Data -> {

                        leaderboard = event.leaderboard
                        connected = true
                        error = null
                    }

                    is LeaderboardEvent.Error -> {

                        connected = false
                        error = event.message
                    }
                }
            }
        }
    }

    RubyScreen {

        RubyHeader(
            title = "Таблица лидеров",
            onBack = onBack
        )

        // Статус соединения
        RubyCard {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            if (connected)
                                Color(0xFF309A59)
                            else
                                RubyRed
                        )
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = when {
                        connected ->
                            "Обновляется в реальном времени"

                        error != null ->
                            "Нет подключения"

                        else ->
                            "Подключение к серверу..."
                    },
                    color = RubyMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (error != null) {

            RubyCard {

                Text(
                    text = error.orEmpty(),
                    color = RubyRed
                )

                Spacer(Modifier.height(12.dp))

                RubyButton(
                    text = "Подключиться снова",
                    onClick = { reload++ }
                )
            }
        }

        if (leaderboard == null && error == null) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    color = RubyRed
                )
            }
        }

        leaderboard?.let { data ->

            RubySectionTitle("Рейтинг пользователей")

            if (data.users.isEmpty()) {

                RubyCard {
                    Text("В рейтинге пока нет пользователей")
                }
            }

            data.users.forEachIndexed { index, user ->

                LeaderboardItem(
                    position = index + 1,
                    user = user,
                    totalCards = data.totalCards
                )
            }
        }
    }
}

@Composable
private fun LeaderboardItem(
    position: Int,
    user: LeaderboardUser,
    totalCards: Int
) {

    RubyCard {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "$position",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = when (position) {
                    1 -> Color(0xFFC49A24)
                    2 -> Color(0xFF888888)
                    3 -> Color(0xFFAD7040)
                    else -> RubyRed
                }
            )

            Spacer(Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(RubySoft),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = user.name.take(1).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = RubyRed
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = user.name,
                    color = RubyInk,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${user.learnedCards} из $totalCards карточек",
                    color = RubyMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = "${user.progress}%",
                fontWeight = FontWeight.Bold,
                color = RubyRed
            )
        }

        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(RubySoft)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth(
                        user.progress.coerceIn(0, 100) / 100f
                    )
                    .fillMaxHeight()
                    .background(RubyRed)
            )
        }
    }
}