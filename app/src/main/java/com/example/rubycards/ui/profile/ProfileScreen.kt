package com.example.rubycards.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.rubycards.network.ProgressDto
import com.example.rubycards.network.RetrofitClient
import com.example.rubycards.ui.theme.*
import com.example.rubycards.utils.SessionManager
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

@Composable
fun ProfileScreen(onBack: () -> Unit) {

    val context = LocalContext.current

    val name = SessionManager.getUserName(context)
        .orEmpty()
        .ifBlank { "Пользователь" }

    val email = SessionManager.getUserEmail(context)
        .orEmpty()
        .ifBlank { "Не указан" }

    val token = SessionManager.getAuthToken(context)

    var statistics by remember {
        mutableStateOf<ProgressDto?>(null)
    }

    var loading by remember {
        mutableStateOf(true)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var reload by remember {
        mutableStateOf(0)
    }

    // Загрузка статистики пользователя
    LaunchedEffect(token, reload) {

        loading = true
        error = null

        try {

            if (token.isNullOrBlank()) {

                error = "Необходима авторизация"

            } else {

                statistics = RetrofitClient.apiService.getProgress(
                    authorization = "Bearer $token"
                )
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: HttpException) {

            error = if (e.code() == 401) {
                "Сессия недействительна. Войди в аккаунт повторно."
            } else {
                "Ошибка сервера: ${e.code()}"
            }

        } catch (e: Exception) {

            error = "Не удалось загрузить статистику"

        } finally {

            loading = false
        }
    }

    RubyScreen {

        RubyHeader("Профиль", onBack)

        // Информация о пользователе
        RubyCard {

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(RubySoft),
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

                Text(
                    text = name,
                    color = RubyInk,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = email,
                    color = RubyMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        RubySectionTitle("Моё обучение")

        when {

            loading -> {

                RubyCard {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = RubyRed
                        )
                    }
                }
            }

            error != null -> {

                RubyCard {

                    Text(
                        text = error.orEmpty(),
                        color = RubyRed
                    )

                    Spacer(Modifier.height(12.dp))

                    RubyButton(
                        text = "Повторить",
                        onClick = { reload++ }
                    )
                }
            }

            else -> {

                statistics?.let { stats ->

                    // Общий прогресс
                    RubyCard {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween,
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = "Общий прогресс",
                                color = RubyInk,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "${stats.progress}%",
                                color = RubyRed,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        ProfileProgressBar(stats.progress)

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "Изучено ${stats.learnedCards} из ${stats.totalCards} карточек",
                            color = RubyMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    // Основная статистика
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        StatItem(
                            title = "Изучено карточек",
                            value = stats.learnedCards.toString(),
                            modifier = Modifier.weight(1f)
                        )

                        StatItem(
                            title = "Точность",
                            value = "${stats.accuracy}%",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        StatItem(
                            title = "Правильных ответов",
                            value = stats.correctAnswers.toString(),
                            modifier = Modifier.weight(1f)
                        )

                        StatItem(
                            title = "Всего попыток",
                            value = stats.totalAnswers.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    RubySectionTitle("Прогресс по темам")

                    RubyCard {

                        stats.topics.forEachIndexed { index, topic ->

                            TopicProgressItem(
                                name = topic.name,
                                progress = topic.progress,
                                totalCards = topic.totalCards
                            )

                            if (index != stats.topics.lastIndex) {

                                Spacer(Modifier.height(16.dp))

                                HorizontalDivider(
                                    color = RubyBorder
                                )

                                Spacer(Modifier.height(16.dp))
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { reload++ },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Обновить статистику")
                    }
                }
            }
        }

        RubySectionTitle("Учётная запись")

        RubyCard {

            RubyInfoRow(
                "Электронная почта",
                email
            )

            HorizontalDivider(
                color = RubyBorder
            )

            RubyInfoRow(
                "Сессия",
                if (SessionManager.isLoggedIn(context)) {
                    "Активна"
                } else {
                    "Не активна"
                }
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

// Карточка отдельного показателя статистики
@Composable
private fun StatItem(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {

    RubyCard(modifier = modifier) {

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = value,
                color = RubyRed,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = title,
                color = RubyMuted,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// Прогресс отдельной темы
@Composable
private fun TopicProgressItem(
    name: String,
    progress: Int,
    totalCards: Int
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = name,
                modifier = Modifier.weight(1f),
                color = RubyInk,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "$progress%",
                color = RubyRed,
                fontWeight = FontWeight.Bold
            )
        }

        ProfileProgressBar(progress)

        Text(
            text = "Карточек в теме: $totalCards",
            color = RubyMuted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

// Индикатор прогресса
@Composable
private fun ProfileProgressBar(progress: Int) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(RubySoft)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth(
                    progress.coerceIn(0, 100) / 100f
                )
                .fillMaxHeight()
                .background(RubyRed)
        )
    }
}