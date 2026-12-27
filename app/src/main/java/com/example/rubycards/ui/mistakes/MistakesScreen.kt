package com.example.rubycards.ui.mistakes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rubycards.network.CardDto
import com.example.rubycards.network.RetrofitClient
import com.example.rubycards.ui.blocks.content.PracticeContent
import com.example.rubycards.ui.theme.*
import com.example.rubycards.utils.SessionManager
import kotlinx.coroutines.CancellationException

@Composable
fun MistakesScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val api = RetrofitClient.apiService

    val token = SessionManager.getAuthToken(context)


    var cards by remember {
        mutableStateOf<List<CardDto>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var retry by remember {
        mutableIntStateOf(0)
    }

    var showPractice by rememberSaveable {
        mutableStateOf(false)
    }


    // Получение карточек с ошибками

    LaunchedEffect(retry, showPractice, token) {

        if (!showPractice) {

            loading = true
            error = null

            try {

                if (token.isNullOrBlank()) {

                    throw IllegalStateException(
                        "Необходима авторизация"
                    )
                }

                cards = api.getMistakes(
                    "Bearer $token"
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                error = e.message ?: "Ошибка загрузки"

            } finally {

                loading = false
            }
        }
    }


    // Системная кнопка «Назад»

    BackHandler(enabled = showPractice) {

        showPractice = false
    }


    if (showPractice) {

        // Прохождение тестирования

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RubyBackground)
                .safeDrawingPadding()
        ) {

            Box(
                modifier = Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                )
            ) {

                RubyHeader(

                    title = "Исправление ошибок",

                    onBack = {

                        showPractice = false
                    }
                )
            }

            PracticeContent(
                blockName = "Работа над ошибками"
            )
        }


    } else {

        // Основной экран

        RubyScreen {

            RubyHeader(
                title = "Работа над ошибками",
                onBack = onBack
            )


            when {

                loading -> {

                    CircularProgressIndicator(
                        color = RubyRed,

                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )
                }


                error != null -> {

                    RubyCard {

                        Text(
                            text = "Ошибка загрузки",
                            color = RubyRed,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = error.orEmpty(),
                            color = RubyMuted
                        )

                        Spacer(Modifier.height(16.dp))

                        RubyButton(
                            text = "Повторить",

                            onClick = {

                                retry++
                            }
                        )
                    }
                }


                cards.isEmpty() -> {

                    RubyCard {

                        Text(
                            text = "✓",

                            color = Color(0xFF238143),

                            style = MaterialTheme
                                .typography.displayMedium
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "Отличная работа!",

                            color = RubyInk,

                            fontWeight = FontWeight.Bold,

                            style = MaterialTheme
                                .typography.titleLarge
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "У тебя нет неисправленных ошибок.",

                            color = RubyMuted
                        )
                    }
                }


                else -> {

                    // Количество ошибок

                    RubyCard {

                        Text(
                            text = "Осталось исправить",

                            color = RubyMuted
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "${cards.size}",

                            color = RubyRed,

                            fontWeight = FontWeight.Bold,

                            style = MaterialTheme
                                .typography.headlineLarge
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Повтори вопросы, которые вызвали трудности.",

                            color = RubyMuted
                        )

                        Spacer(Modifier.height(16.dp))

                        RubyButton(
                            text = "Начать повторение",

                            onClick = {

                                showPractice = true
                            }
                        )
                    }


                    RubySectionTitle(
                        "Вопросы для повторения"
                    )


                    // Список карточек

                    cards.forEach { card ->

                        RubyCard {

                            Text(
                                text = "Требуется повторение",

                                color = RubyRed,

                                style = MaterialTheme
                                    .typography.bodySmall
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = card.question,

                                color = RubyInk,

                                fontWeight = FontWeight.Medium
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = "${card.options.size} вариантов ответа",

                                color = RubyMuted,

                                style = MaterialTheme
                                    .typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}