package com.example.rubycards.ui.blocks.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rubycards.network.CardDto
import com.example.rubycards.network.RetrofitClient
import com.example.rubycards.network.SubmitAnswerRequest
import com.example.rubycards.utils.SessionManager
import com.example.rubycards.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun PracticeContent(blockName: String) {

    val context = LocalContext.current
    val api = RetrofitClient.apiService
    val token = SessionManager.getAuthToken(context)

    val isMistakesMode = blockName == "Работа над ошибками"

    var questions by remember {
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


    // Загрузка вопросов

    LaunchedEffect(blockName, retry, token) {

        loading = true
        error = null

        try {

            questions = when (blockName) {


                // Все учебные карточки

                "Практика" -> api.getAllCards()


                // Избранные карточки

                "Избранное" -> {

                    if (token.isNullOrBlank()) {
                        throw IllegalStateException(
                            "Необходима авторизация"
                        )
                    }

                    api.getFavorites("Bearer $token")
                }


                // Работа над ошибками

                "Работа над ошибками" -> {

                    if (token.isNullOrBlank()) {
                        throw IllegalStateException(
                            "Необходима авторизация"
                        )
                    }

                    api.getMistakes("Bearer $token")
                }


                // Карточки выбранной темы

                else -> {

                    val topic = api.getTopics()
                        .firstOrNull {
                            it.name == blockName
                        }

                    if (topic != null) {

                        api.getTopicCards(topic.id)

                    } else {

                        emptyList()
                    }
                }
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            error = e.message ?: "Ошибка соединения"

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
                    .fillMaxWidth()
                    .padding(20.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Ошибка загрузки",
                    color = RubyRed,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = error.orEmpty(),
                    color = RubyMuted
                )

                RubyButton(
                    text = "Повторить",
                    onClick = { retry++ }
                )
            }
        }


        questions.isEmpty() -> {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                if (isMistakesMode) {

                    Text(
                        text = "✓",

                        color = Color(0xFF238143),

                        style = MaterialTheme
                            .typography.displayMedium
                    )
                }

                Text(
                    text = when (blockName) {

                        "Избранное" ->
                            "У вас пока нет избранных карточек"

                        "Работа над ошибками" ->
                            "Все ошибки исправлены!"

                        else ->
                            "В этом разделе пока нет карточек"
                    },

                    color = if (isMistakesMode)
                        Color(0xFF238143)
                    else
                        RubyMuted,

                    fontWeight = FontWeight.Medium
                )
            }
        }


        else -> {

            key(blockName, questions.map { it.id }, retry) {

                PracticeSession(

                    questions = questions,

                    isMistakesMode = isMistakesMode,

                    onReload = {

                        retry++
                    }
                )
            }
        }
    }
}


@Composable
private fun PracticeSession(
    questions: List<CardDto>,
    isMistakesMode: Boolean,
    onReload: () -> Unit
) {

    val context = LocalContext.current
    val api = RetrofitClient.apiService
    val scope = rememberCoroutineScope()


    // Режим обучения

    var mode by rememberSaveable {

        mutableIntStateOf(
            if (isMistakesMode) 1 else 0
        )
    }


    // Состояние карточек

    var cardIndex by rememberSaveable {
        mutableIntStateOf(0)
    }

    var revealed by rememberSaveable {
        mutableStateOf(false)
    }

    var flashAnswers by rememberSaveable {
        mutableStateOf(arrayListOf<String>())
    }

    var flashExplanation by rememberSaveable {
        mutableStateOf("")
    }


    // Состояние тестирования

    var questionIndex by rememberSaveable {
        mutableIntStateOf(0)
    }

    var selected by rememberSaveable {
        mutableStateOf(arrayListOf<Int>())
    }

    var checked by rememberSaveable {
        mutableStateOf(false)
    }

    var correctCount by rememberSaveable {
        mutableIntStateOf(0)
    }

    var finished by rememberSaveable {
        mutableStateOf(false)
    }

    var isCorrect by rememberSaveable {
        mutableStateOf(false)
    }

    var testCorrectOptions by rememberSaveable {
        mutableStateOf(arrayListOf<Int>())
    }

    var testExplanation by rememberSaveable {
        mutableStateOf("")
    }


    // Сетевые запросы

    var answerLoading by remember {
        mutableStateOf(false)
    }

    var answerError by remember {
        mutableStateOf<String?>(null)
    }


    fun runRequest(action: suspend () -> Unit) {

        if (answerLoading) return

        answerLoading = true
        answerError = null

        scope.launch {

            try {

                action()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                answerError =
                    e.message ?: "Ошибка соединения"

            } finally {

                answerLoading = false
            }
        }
    }


    // Сброс тестирования

    fun resetTest() {

        if (isMistakesMode) {

            // Загружаем только оставшиеся ошибки

            onReload()

            return
        }

        questionIndex = 0
        selected = arrayListOf()
        checked = false
        correctCount = 0
        finished = false
        isCorrect = false
        testCorrectOptions = arrayListOf()
        testExplanation = ""
        answerError = null
    }


    // Переключение карточек

    fun changeCard(index: Int) {

        cardIndex = index
        revealed = false
        flashAnswers = arrayListOf()
        flashExplanation = ""
        answerError = null
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RubyBackground)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 20.dp,
                vertical = 12.dp
            ),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {


        // Переключение режимов

        if (!isMistakesMode) {

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                ModeButton(

                    text = "Карточки",

                    active = mode == 0,

                    enabled = !answerLoading,

                    modifier = Modifier.weight(1f),

                    onClick = {
                        mode = 0
                        answerError = null
                    }
                )


                ModeButton(

                    text = "Тест",

                    active = mode == 1,

                    enabled = !answerLoading,

                    modifier = Modifier.weight(1f),

                    onClick = {
                        mode = 1
                        answerError = null
                    }
                )
            }
        }


        // РЕЖИМ КАРТОЧЕК

        if (mode == 0 && !isMistakesMode) {

            val card = questions[cardIndex]

            ProgressLabel(
                "Карточка ${cardIndex + 1} из ${questions.size}",
                cardIndex + 1,
                questions.size
            )


            RubyCard {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "Вопрос",

                        color = RubyMuted,

                        modifier = Modifier.weight(1f)
                    )

                    key(card.id) {
                        FavoriteButton(cardId = card.id)
                    }
                }


                Spacer(Modifier.height(12.dp))


                Text(
                    text = card.question,

                    color = RubyInk,

                    fontWeight = FontWeight.Bold,

                    style = MaterialTheme
                        .typography.headlineSmall
                )


                Spacer(Modifier.height(24.dp))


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
                                text = "Правильный ответ",

                                color = RubyDeep,

                                fontWeight = FontWeight.Bold
                            )


                            flashAnswers.forEach { answer ->

                                Text(
                                    text = "• $answer",

                                    color = RubyInk
                                )
                            }


                            Text(
                                text = flashExplanation,

                                color = RubyMuted
                            )
                        }
                    }


                } else {

                    PracticeButton(

                        text = if (answerLoading)
                            "Загрузка..."
                        else
                            "Показать ответ",

                        enabled = !answerLoading,

                        onClick = {

                            runRequest {

                                val response =
                                    api.getCardAnswer(card.id)

                                flashAnswers =
                                    ArrayList(
                                        response.correctAnswers
                                    )

                                flashExplanation =
                                    response.explanation

                                revealed = true
                            }
                        }
                    )
                }
            }


            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                OutlinedButton(

                    modifier = Modifier.weight(1f),

                    enabled =
                        cardIndex > 0 && !answerLoading,

                    onClick = {

                        changeCard(cardIndex - 1)
                    }
                ) {

                    Text("Назад")
                }


                Button(

                    modifier = Modifier.weight(1f),

                    enabled =
                        cardIndex < questions.lastIndex &&
                                !answerLoading,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = RubyRed
                    ),

                    onClick = {

                        changeCard(cardIndex + 1)
                    }
                ) {

                    Text("Далее")
                }
            }


            // РЕЗУЛЬТАТ ТЕСТИРОВАНИЯ

        } else if (finished) {

            RubyCard {

                Text(
                    text = if (isMistakesMode)
                        "Повторение завершено!"
                    else
                        "Тест завершён!",

                    color = RubyRed,

                    fontWeight = FontWeight.Bold,

                    style = MaterialTheme
                        .typography.headlineSmall
                )


                Spacer(Modifier.height(16.dp))


                Text(
                    text =
                        "$correctCount из ${questions.size}",

                    color = RubyInk,

                    fontWeight = FontWeight.Bold,

                    style = MaterialTheme
                        .typography.headlineMedium
                )


                val percent =
                    correctCount * 100 / questions.size


                if (isMistakesMode) {

                    Text(
                        text =
                            "Исправлено ошибок: $correctCount",

                        color = Color(0xFF238143)
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text =
                            "Осталось из этого теста: " +
                                    "${questions.size - correctCount}",

                        color = RubyMuted
                    )


                } else {

                    Text(
                        text =
                            "Правильных ответов: $percent%",

                        color = RubyMuted
                    )
                }


                Spacer(Modifier.height(24.dp))


                RubyButton(

                    text = if (isMistakesMode)
                        "Повторить оставшиеся ошибки"
                    else
                        "Пройти ещё раз",

                    onClick = {

                        resetTest()
                    }
                )
            }


            // РЕЖИМ ТЕСТИРОВАНИЯ

        } else {

            val card = questions[questionIndex]


            ProgressLabel(
                "Вопрос ${questionIndex + 1} из ${questions.size}",
                questionIndex + 1,
                questions.size
            )


            RubyCard {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "Выберите правильные ответы",

                        color = RubyMuted,

                        modifier = Modifier.weight(1f)
                    )


                    key(card.id) {

                        FavoriteButton(cardId = card.id)
                    }
                }


                Spacer(Modifier.height(12.dp))


                Text(
                    text = card.question,

                    color = RubyInk,

                    fontWeight = FontWeight.Bold,

                    style = MaterialTheme
                        .typography.titleLarge
                )


                Spacer(Modifier.height(16.dp))


                card.options.forEachIndexed { index, option ->

                    val isSelected =
                        selected.contains(index)


                    val background = when {

                        checked &&
                                testCorrectOptions.contains(index) ->

                            Color(0xFFE0F2E5)


                        checked && isSelected ->

                            Color(0xFFFFE2E2)


                        isSelected -> RubySoft


                        else -> Color.White
                    }


                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),

                        color = background,

                        shape = RoundedCornerShape(12.dp)
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(

                                    value = isSelected,

                                    enabled =
                                        !checked &&
                                                !answerLoading,

                                    onValueChange = { value ->

                                        val updated =
                                            ArrayList(selected)

                                        if (value) {

                                            updated.add(index)

                                        } else {

                                            updated.remove(index)
                                        }

                                        selected = updated
                                    }
                                )
                                .padding(8.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Checkbox(

                                checked = isSelected,

                                onCheckedChange = null,

                                enabled =
                                    !checked &&
                                            !answerLoading,

                                colors =
                                    CheckboxDefaults.colors(
                                        checkedColor = RubyRed
                                    )
                            )


                            Text(
                                text = option,

                                color = RubyInk,

                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }


                if (checked) {

                    Spacer(Modifier.height(16.dp))


                    Text(
                        text = when {

                            isCorrect && isMistakesMode ->

                                "Ошибка исправлена!"

                            isCorrect ->

                                "Правильно!"

                            else ->

                                "Неправильно"
                        },

                        color = if (isCorrect)

                            Color(0xFF238143)

                        else

                            RubyRed,

                        fontWeight = FontWeight.Bold
                    )


                    Spacer(Modifier.height(8.dp))


                    Text(
                        text = testExplanation,

                        color = RubyInk
                    )
                }
            }


            if (!checked) {

                PracticeButton(

                    text = if (answerLoading)

                        "Проверка..."

                    else

                        "Проверить ответ",


                    enabled =
                        selected.isNotEmpty() &&
                                !answerLoading,


                    onClick = {

                        val submittedOptions =
                            selected.toList()


                        runRequest {

                            val token =
                                SessionManager
                                    .getAuthToken(context)
                                    ?: error(
                                        "Необходима авторизация"
                                    )


                            val response =
                                api.submitAnswer(

                                    card.id,

                                    "Bearer $token",

                                    SubmitAnswerRequest(
                                        submittedOptions
                                    )
                                )


                            isCorrect = response.correct


                            testCorrectOptions =
                                ArrayList(
                                    response.correctOptions
                                )


                            testExplanation =
                                response.explanation


                            checked = true


                            if (response.correct) {

                                correctCount++
                            }
                        }
                    }
                )


            } else {

                RubyButton(

                    text = if (
                        questionIndex == questions.lastIndex
                    )

                        "Завершить тест"

                    else

                        "Следующий вопрос",


                    onClick = {

                        if (
                            questionIndex ==
                            questions.lastIndex
                        ) {

                            finished = true

                        } else {

                            questionIndex++

                            selected = arrayListOf()

                            checked = false

                            isCorrect = false

                            testCorrectOptions = arrayListOf()

                            testExplanation = ""

                            answerError = null
                        }
                    }
                )
            }
        }


        answerError?.let {

            Text(
                text = it,

                color = RubyRed
            )
        }
    }
}


@Composable
private fun ModeButton(
    text: String,
    active: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Button(
        modifier = modifier,

        enabled = enabled,

        onClick = onClick,

        colors = ButtonDefaults.buttonColors(

            containerColor = if (active)

                RubyRed

            else

                RubySoft,


            contentColor = if (active)

                Color.White

            else

                RubyRed
        )
    ) {

        Text(text)
    }
}


@Composable
private fun ProgressLabel(
    text: String,
    current: Int,
    total: Int
) {

    Column(
        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = text,

            color = RubyMuted
        )


        LinearProgressIndicator(

            progress = {

                current.toFloat() /
                        total.coerceAtLeast(1)
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),

            color = RubyRed,

            trackColor = RubySoft
        )
    }
}


@Composable
private fun PracticeButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {

    Button(

        modifier = Modifier.fillMaxWidth(),

        enabled = enabled,

        onClick = onClick,

        colors = ButtonDefaults.buttonColors(
            containerColor = RubyRed
        )
    ) {

        Text(text)
    }
}