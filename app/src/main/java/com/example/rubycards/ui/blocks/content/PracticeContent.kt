package com.example.rubycards.ui.blocks.content

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.rubycards.ui.theme.*
import com.example.rubycards.network.CardDto
import com.example.rubycards.network.RetrofitClient
import com.example.rubycards.network.SubmitAnswerRequest
import com.example.rubycards.utils.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun PracticeContent(blockName: String) {

    val api = RetrofitClient.apiService

    var questions by remember(blockName) {
        mutableStateOf<List<CardDto>>(emptyList())
    }

    var loading by remember(blockName) {
        mutableStateOf(true)
    }

    var error by remember(blockName) {
        mutableStateOf<String?>(null)
    }

    var reload by remember(blockName) {
        mutableStateOf(0)
    }

    // Получаем вопросы с сервера
    LaunchedEffect(blockName, reload) {

        loading = true
        error = null

        try {

            questions = if (blockName == "Практика") {

                api.getAllCards()

            } else {

                val topics = api.getTopics()

                val topic = topics.firstOrNull {
                    it.name.equals(blockName, ignoreCase = true)
                } ?: throw IllegalStateException("Тема не найдена")

                api.getTopicCards(topic.id)
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            error = e.message ?: "Не удалось загрузить карточки"

        } finally {

            loading = false
        }
    }

    when {

        loading -> {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    color = RubyRed
                )
            }
        }

        error != null -> {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Ошибка загрузки",
                    fontWeight = FontWeight.Bold,
                    color = RubyRed
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = error.orEmpty(),
                    textAlign = TextAlign.Center,
                    color = RubyMuted
                )

                Spacer(Modifier.height(16.dp))

                RubyButton(
                    text = "Повторить",
                    onClick = { reload++ }
                )
            }
        }

        questions.isEmpty() -> {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Text("В этой теме пока нет карточек")
            }
        }

        else -> {

            key(blockName, questions.map { it.id }) {
                PracticeSession(questions)
            }
        }
    }
}

@Composable
private fun PracticeSession(questions: List<CardDto>) {

    val context = LocalContext.current
    val api = RetrofitClient.apiService
    val scope = rememberCoroutineScope()

    // Режим обучения
    var mode by rememberSaveable {
        mutableStateOf(0)
    }

    // Состояние карточек
    var cardIndex by rememberSaveable {
        mutableStateOf(0)
    }

    var revealed by rememberSaveable {
        mutableStateOf(false)
    }

    // Состояние тестирования
    var questionIndex by rememberSaveable {
        mutableStateOf(0)
    }

    var selected by rememberSaveable {
        mutableStateOf(arrayListOf<Int>())
    }

    var checked by rememberSaveable {
        mutableStateOf(false)
    }

    var correctCount by rememberSaveable {
        mutableStateOf(0)
    }

    var finished by rememberSaveable {
        mutableStateOf(false)
    }

    // Ответы для карточек
    var flashAnswers by rememberSaveable {
        mutableStateOf(arrayListOf<String>())
    }

    var flashExplanation by rememberSaveable {
        mutableStateOf("")
    }

    // Результаты проверки на сервере
    var testCorrectOptions by rememberSaveable {
        mutableStateOf(arrayListOf<Int>())
    }

    var testExplanation by rememberSaveable {
        mutableStateOf("")
    }

    var isCorrect by rememberSaveable {
        mutableStateOf(false)
    }

    var answerLoading by remember {
        mutableStateOf(false)
    }

    var answerError by remember {
        mutableStateOf<String?>(null)
    }

    // Выполнение сетевого запроса
    fun runRequest(action: suspend () -> Unit) {

        if (answerLoading) return

        answerLoading = true
        answerError = null

        scope.launch {

            try {

                action()

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                answerError = if (e.code() == 401) {

                    "Необходима повторная авторизация"

                } else {

                    "Ошибка сервера: ${e.code()}"
                }

            } catch (e: Exception) {

                answerError = "Ошибка соединения. Попробуй снова."

            } finally {

                answerLoading = false
            }
        }
    }

    // Получение ответа в режиме карточек
    fun revealAnswer(cardId: Int) {

        runRequest {

            val response = api.getCardAnswer(cardId)

            flashAnswers = ArrayList(response.correctAnswers)
            flashExplanation = response.explanation
            revealed = true
        }
    }

    // Проверка ответа и сохранение результата
    fun submitAnswer(cardId: Int) {

        val token = SessionManager.getAuthToken(context)

        if (token.isNullOrBlank()) {

            answerError = "Необходима авторизация"
            return
        }

        val selectedOptions = selected.toList()

        runRequest {

            val response = api.submitAnswer(
                cardId = cardId,
                authorization = "Bearer $token",
                request = SubmitAnswerRequest(
                    selectedOptions = selectedOptions
                )
            )

            testCorrectOptions =
                ArrayList(response.correctOptions)

            testExplanation = response.explanation

            isCorrect = response.correct

            if (isCorrect) {
                correctCount++
            }

            checked = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Переключение между карточками и тестом
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            ModeButton(
                text = "Карточки",
                selected = mode == 0,
                modifier = Modifier.weight(1f),
                enabled = !answerLoading
            ) {

                mode = 0
                answerError = null
            }

            ModeButton(
                text = "Тест",
                selected = mode == 1,
                modifier = Modifier.weight(1f),
                enabled = !answerLoading
            ) {

                mode = 1
                answerError = null
            }
        }

        // Режим карточек
        if (mode == 0) {

            val item = questions[cardIndex]

            ProgressLabel(
                label = "Карточка ${cardIndex + 1} из ${questions.size}",
                current = cardIndex + 1,
                total = questions.size
            )

            RubyCard {

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = item.question,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = RubyInk
                    )

                    if (revealed) {

                        Surface(
                            color = RubySoft,
                            shape = RoundedCornerShape(14.dp)
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = "Правильный ответ:",
                                    fontWeight = FontWeight.Bold,
                                    color = RubyDeep
                                )

                                flashAnswers.forEach { answer ->

                                    Text(
                                        text = "• $answer",
                                        color = RubyInk,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Text(
                                    text = flashExplanation,
                                    color = RubyMuted
                                )
                            }
                        }

                    } else {

                        Text(
                            text = "Попробуй ответить самостоятельно.",
                            color = RubyMuted
                        )
                    }
                }
            }

            Button(
                enabled = !answerLoading,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),

                shape = RoundedCornerShape(14.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = RubyRed
                ),

                onClick = {

                    if (revealed) {

                        revealed = false

                    } else {

                        revealAnswer(item.id)
                    }
                }
            ) {

                Text(
                    text = when {

                        answerLoading -> "Загрузка..."

                        revealed -> "Скрыть ответ"

                        else -> "Показать ответ"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedButton(
                    onClick = {

                        cardIndex--
                        revealed = false
                        answerError = null
                    },
                    enabled = cardIndex > 0 && !answerLoading,
                    modifier = Modifier.weight(1f)
                ) {

                    Text("Назад")
                }

                OutlinedButton(
                    onClick = {

                        cardIndex = (cardIndex + 1) % questions.size

                        revealed = false
                        answerError = null
                    },
                    enabled = !answerLoading,
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        if (cardIndex == questions.lastIndex)
                            "Сначала"
                        else
                            "Далее"
                    )
                }
            }

            // Экран результатов теста
        } else if (finished) {

            RubyCard {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Тест завершён",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = RubyInk
                    )

                    Text(
                        text = "$correctCount / ${questions.size}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = RubyRed
                    )

                    Text(
                        text = "Правильных ответов",
                        color = RubyMuted
                    )

                    ProfileTestProgress(
                        correctCount = correctCount,
                        total = questions.size
                    )

                    Text(
                        text = if (correctCount == questions.size) {

                            "Отличная работа!"

                        } else {

                            "Повтори карточки и попробуй снова."
                        },
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Результаты сохранены в профиле",
                        color = RubyMuted,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }

            RubyButton(
                text = "Пройти ещё раз",
                onClick = {

                    questionIndex = 0
                    selected = arrayListOf()
                    testCorrectOptions = arrayListOf()
                    testExplanation = ""
                    isCorrect = false
                    checked = false
                    correctCount = 0
                    finished = false
                    answerError = null
                }
            )

            OutlinedButton(
                onClick = { mode = 0 },
                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Вернуться к карточкам")
            }

            // Режим тестирования
        } else {

            val item = questions[questionIndex]

            ProgressLabel(
                label = "Вопрос ${questionIndex + 1} из ${questions.size}",
                current = questionIndex + 1,
                total = questions.size
            )

            RubyCard {

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = item.question,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = RubyInk
                    )

                    Text(
                        text = "Выбери все правильные варианты ответа.",
                        color = RubyMuted,
                        style = MaterialTheme.typography.bodySmall
                    )

                    item.options.forEachIndexed { index, answer ->

                        AnswerOption(
                            answer = answer,

                            selected = index in selected,

                            correct = checked &&
                                    index in testCorrectOptions,

                            wrong = checked &&
                                    index in selected &&
                                    index !in testCorrectOptions,

                            enabled = !checked && !answerLoading,

                            onClick = {

                                val updated = ArrayList(selected)

                                if (index in updated) {

                                    updated.remove(index)

                                } else {

                                    updated.add(index)
                                }

                                selected = updated
                            }
                        )
                    }

                    if (checked) {

                        Text(
                            text = if (isCorrect) {

                                "Правильно!"

                            } else {

                                "Неверный ответ"
                            },

                            color = if (isCorrect) {

                                Color(0xFF277447)

                            } else {

                                RubyRed
                            },

                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = testExplanation,
                            color = RubyMuted
                        )
                    }
                }
            }

            Button(
                enabled = selected.isNotEmpty() && !answerLoading,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),

                shape = RoundedCornerShape(14.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = RubyRed
                ),

                onClick = {

                    if (!checked) {

                        submitAnswer(item.id)

                    } else if (questionIndex == questions.lastIndex) {

                        finished = true

                    } else {

                        questionIndex++

                        selected = arrayListOf()
                        testCorrectOptions = arrayListOf()
                        testExplanation = ""

                        checked = false
                        isCorrect = false
                        answerError = null
                    }
                }
            ) {

                Text(
                    text = when {

                        answerLoading -> "Проверяем ответ..."

                        !checked -> "Проверить ответ"

                        questionIndex == questions.lastIndex ->
                            "Посмотреть результат"

                        else -> "Следующий вопрос"
                    },

                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (answerError != null) {

            Text(
                text = answerError.orEmpty(),
                color = RubyRed
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}

// Переключатель режима
@Composable
private fun ModeButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),

        shape = RoundedCornerShape(12.dp),

        color = if (selected) RubySoft else Color.White,

        border = BorderStroke(
            1.dp,
            if (selected) RubyRed else RubyBorder
        )
    ) {

        Text(
            text = text,
            modifier = Modifier.padding(14.dp),
            textAlign = TextAlign.Center,
            color = if (selected) RubyRed else RubyInk,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Индикатор прогресса
@Composable
private fun ProgressLabel(
    label: String,
    current: Int,
    total: Int
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = label,
            color = RubyMuted,
            style = MaterialTheme.typography.bodySmall
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(RubySoft)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth(current.toFloat() / total)
                    .fillMaxHeight()
                    .background(RubyRed)
            )
        }
    }
}

// Вариант ответа
@Composable
private fun AnswerOption(
    answer: String,
    selected: Boolean,
    correct: Boolean,
    wrong: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {

    val backgroundColor = when {

        correct -> Color(0xFFE4F4E8)

        wrong -> Color(0xFFFFE2E2)

        selected -> RubySoft

        else -> Color.White
    }

    val borderColor = when {

        correct -> Color(0xFF3A9256)

        wrong -> RubyRed

        selected -> RubyRed

        else -> RubyBorder
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),

        shape = RoundedCornerShape(12.dp),

        color = backgroundColor,

        border = BorderStroke(
            1.dp,
            borderColor
        )
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Checkbox(
                checked = selected,
                onCheckedChange = null,
                enabled = enabled,
                colors = CheckboxDefaults.colors(
                    checkedColor = RubyRed
                )
            )

            Spacer(Modifier.width(12.dp))

            Text(
                text = answer,
                modifier = Modifier.weight(1f),
                color = RubyInk
            )

            if (correct) {

                Text(
                    text = "✓",
                    color = Color(0xFF277447),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Процент правильных ответов после теста
@Composable
private fun ProfileTestProgress(
    correctCount: Int,
    total: Int
) {

    val percent = if (total == 0) {

        0

    } else {

        (correctCount * 100f / total).toInt()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "$percent%",
            color = RubyRed,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(RubySoft)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth(percent / 100f)
                    .fillMaxHeight()
                    .background(RubyRed)
            )
        }
    }
}