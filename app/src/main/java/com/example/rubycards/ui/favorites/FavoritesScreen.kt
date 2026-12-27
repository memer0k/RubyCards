package com.example.rubycards.ui.favorites

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rubycards.network.CardDto
import com.example.rubycards.network.RetrofitClient
import com.example.rubycards.ui.blocks.content.PracticeContent
import com.example.rubycards.ui.theme.*
import com.example.rubycards.utils.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun FavoritesScreen(onBack: () -> Unit) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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

    var removingId by remember {
        mutableStateOf<Int?>(null)
    }

    var showPractice by rememberSaveable {
        mutableStateOf(false)
    }


    // Загрузка избранных карточек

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

                cards = api.getFavorites("Bearer $token")

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                error = e.message ?: "Ошибка загрузки"

            } finally {
                loading = false
            }
        }
    }


    // Обработка системной кнопки «Назад»

    BackHandler(enabled = showPractice) {
        showPractice = false
    }


    // Режим обучения

    if (showPractice) {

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
                    title = "Повторение",
                    onBack = { showPractice = false }
                )
            }

            PracticeContent(
                blockName = "Избранное"
            )
        }

    } else {

        // Список избранных карточек

        RubyScreen {

            RubyHeader(
                title = "Избранное",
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
                            text = "Ошибка",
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
                            onClick = { retry++ }
                        )
                    }
                }

                cards.isEmpty() -> {

                    RubyCard {

                        Text(
                            text = "☆",
                            color = RubyRed,
                            style = MaterialTheme.typography.displayMedium
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "Пока здесь пусто",
                            color = RubyInk,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Добавляйте карточки в избранное " +
                                    "во время обучения, чтобы повторять их позже.",
                            color = RubyMuted
                        )
                    }
                }

                else -> {

                    RubyCard {

                        Text(
                            text = "Сохранённые карточки",
                            color = RubyMuted
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "${cards.size}",
                            color = RubyRed,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Spacer(Modifier.height(16.dp))

                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = removingId == null,

                            colors = ButtonDefaults.buttonColors(
                                containerColor = RubyRed
                            ),

                            onClick = {
                                showPractice = true
                            }
                        ) {
                            Text("Начать повторение")
                        }
                    }

                    RubySectionTitle("Мои избранные карточки")

                    cards.forEach { card ->

                        key(card.id) {

                            RubyCard {

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = card.question,
                                        color = RubyInk,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )

                                    TextButton(
                                        enabled = removingId == null &&
                                                !token.isNullOrBlank(),

                                        onClick = {

                                            removingId = card.id

                                            scope.launch {

                                                try {

                                                    val response =
                                                        api.removeFavorite(
                                                            card.id,
                                                            "Bearer $token"
                                                        )

                                                    if (!response.isSuccessful) {
                                                        throw HttpException(
                                                            response
                                                        )
                                                    }

                                                    cards = cards.filter {
                                                        it.id != card.id
                                                    }

                                                } catch (
                                                    e: CancellationException
                                                ) {
                                                    throw e

                                                } catch (e: Exception) {
                                                    error =
                                                        "Не удалось удалить карточку"

                                                } finally {
                                                    removingId = null
                                                }
                                            }
                                        }
                                    ) {

                                        Text(
                                            text = if (
                                                removingId == card.id
                                            )
                                                "..."
                                            else
                                                "★",

                                            color = RubyRed,
                                            style = MaterialTheme
                                                .typography.headlineSmall
                                        )
                                    }
                                }

                                Text(
                                    text = "${card.options.size} вариантов ответа",
                                    color = RubyMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}