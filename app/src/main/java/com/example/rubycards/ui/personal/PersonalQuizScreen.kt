package com.example.rubycards.ui.personal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rubycards.network.PersonalCardDto
import com.example.rubycards.network.PersonalAnswerResponse
import com.example.rubycards.network.SubmitAnswerRequest
import com.example.rubycards.network.RetrofitClient
import com.example.rubycards.ui.theme.*
import com.example.rubycards.utils.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun PersonalQuizScreen(
    cards: List<PersonalCardDto>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val api = RetrofitClient.apiService
    val scope = rememberCoroutineScope()

    var questionIndex by remember {
        mutableStateOf(0)
    }

    var selected by remember {
        mutableStateOf<Set<Int>>(emptySet())
    }

    var result by remember {
        mutableStateOf<PersonalAnswerResponse?>(null)
    }

    var correctCount by remember {
        mutableStateOf(0)
    }

    var finished by remember {
        mutableStateOf(false)
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    BackHandler(onBack = onBack)

    RubyScreen {

        RubyHeader(
            title = "Мой тест",
            onBack = onBack
        )

        if (cards.isEmpty()) {

            Text("Добавь хотя бы одну карточку.")

        } else if (finished) {

            RubyCard {

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        text = "Тест завершён",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "$correctCount / ${cards.size}",
                        style = MaterialTheme.typography.displayMedium,
                        color = RubyRed,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Правильных ответов",
                        color = RubyMuted
                    )

                    Text(
                        text = "${correctCount * 100 / cards.size}%",
                        style = MaterialTheme.typography.headlineSmall,
                        color = RubyRed
                    )
                }
            }

            RubyButton(
                text = "Пройти ещё раз",
                onClick = {
                    questionIndex = 0
                    selected = emptySet()
                    result = null
                    correctCount = 0
                    finished = false
                    error = null
                }
            )

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Вернуться к карточкам")
            }

        } else {

            val card = cards[questionIndex]
            val answer = result

            Text(
                text = "Вопрос ${questionIndex + 1} из ${cards.size}",
                color = RubyMuted
            )

            RubyCard {

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = card.question,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = RubyInk
                    )

                    Text(
                        text = "Выбери все правильные варианты",
                        color = RubyMuted
                    )

                    card.options.forEachIndexed { index, option ->

                        val correct = answer != null &&
                                index in answer.correctOptions

                        val wrong = answer != null &&
                                index in selected &&
                                index !in answer.correctOptions

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    enabled = !loading && answer == null
                                ) {

                                    selected =
                                        if (index in selected) {
                                            selected - index
                                        } else {
                                            selected + index
                                        }
                                },

                            shape = RoundedCornerShape(12.dp),

                            color = when {
                                correct -> Color(0xFFE4F4E8)
                                wrong -> Color(0xFFFFE2E2)
                                index in selected -> RubySoft
                                else -> Color.White
                            },

                            border = BorderStroke(
                                1.dp,
                                when {
                                    correct -> Color(0xFF309A59)
                                    wrong -> RubyRed
                                    index in selected -> RubyRed
                                    else -> RubyBorder
                                }
                            )
                        ) {

                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Checkbox(
                                    checked = index in selected,
                                    onCheckedChange = null,
                                    enabled = answer == null && !loading
                                )

                                Spacer(Modifier.width(8.dp))

                                Text(
                                    text = option,
                                    modifier = Modifier.weight(1f),
                                    color = RubyInk
                                )

                                if (correct) {
                                    Text(
                                        text = "✓",
                                        color = Color(0xFF309A59),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    answer?.let {

                        Text(
                            text = if (it.correct)
                                "Правильно!"
                            else
                                "Неверный ответ",

                            color = if (it.correct)
                                Color(0xFF309A59)
                            else
                                RubyRed,

                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = it.explanation,
                            color = RubyMuted
                        )
                    }
                }
            }

            Button(
                enabled = !loading &&
                        (selected.isNotEmpty() || result != null),

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = RubyRed
                ),

                onClick = {

                    if (result == null) {

                        val token = SessionManager.getAuthToken(context)

                        if (token.isNullOrBlank()) {

                            error = "Необходима авторизация"

                        } else if (!loading) {

                            loading = true
                            error = null

                            val selectedOptions = selected.sorted()

                            scope.launch {

                                try {

                                    val response = api.submitPersonalAnswer(
                                        id = card.id,
                                        authorization = "Bearer $token",
                                        request = SubmitAnswerRequest(
                                            selectedOptions
                                        )
                                    )

                                    result = response

                                    if (response.correct) {
                                        correctCount++
                                    }

                                } catch (e: CancellationException) {

                                    throw e

                                } catch (e: Exception) {

                                    error = "Не удалось проверить ответ"

                                } finally {

                                    loading = false
                                }
                            }
                        }

                    } else if (questionIndex == cards.lastIndex) {

                        finished = true

                    } else {

                        questionIndex++
                        selected = emptySet()
                        result = null
                        error = null
                    }
                }
            ) {

                Text(
                    text = when {

                        loading -> "Проверяем..."

                        result == null -> "Проверить ответ"

                        questionIndex == cards.lastIndex ->
                            "Посмотреть результат"

                        else -> "Следующий вопрос"
                    }
                )
            }

            error?.let {
                Text(it, color = RubyRed)
            }
        }
    }
}