package com.example.rubycards.ui.personal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rubycards.network.PersonalCardDto
import com.example.rubycards.network.PersonalCardInput
import com.example.rubycards.network.PersonalCardRequest
import com.example.rubycards.network.RetrofitClient
import com.example.rubycards.ui.theme.*
import com.example.rubycards.utils.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun PersonalCardsScreen(onBack: () -> Unit) {

    val context = LocalContext.current
    val token = SessionManager.getAuthToken(context)
    val api = RetrofitClient.apiService
    val scope = rememberCoroutineScope()

    var cards by remember {
        mutableStateOf<List<PersonalCardDto>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    var busy by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var reload by remember {
        mutableStateOf(0)
    }

    var formOpen by remember {
        mutableStateOf(false)
    }

    var editingCard by remember {
        mutableStateOf<PersonalCardDto?>(null)
    }

    var deletingCard by remember {
        mutableStateOf<PersonalCardDto?>(null)
    }

    var expandedId by remember {
        mutableStateOf<Int?>(null)
    }

    // Карточки для собственного тестирования
    var quizCards by remember {
        mutableStateOf<List<PersonalCardDto>?>(null)
    }

    // Переход на экран тестирования
    val activeQuiz = quizCards

    if (activeQuiz != null) {

        PersonalQuizScreen(
            cards = activeQuiz,
            onBack = {
                quizCards = null
            }
        )

        return
    }

    // Обработка возврата назад
    fun navigateBack() {

        if (!busy) {

            if (formOpen) {

                formOpen = false
                editingCard = null
                error = null

            } else {

                onBack()
            }
        }
    }

    BackHandler {
        navigateBack()
    }

    // Загрузка карточек с сервера
    LaunchedEffect(token, reload) {

        loading = true
        error = null

        try {

            if (token.isNullOrBlank()) {

                error = "Необходима авторизация"

            } else {

                cards = api.getPersonalCards(
                    "Bearer $token"
                )
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            error = "Не удалось загрузить карточки"

        } finally {

            loading = false
        }
    }

    // Выполнение сетевого запроса
    fun runRequest(action: suspend () -> Unit) {

        if (busy) return

        busy = true
        error = null

        scope.launch {

            try {

                action()

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                error = when (e.code()) {

                    401 -> "Необходима повторная авторизация"

                    422 -> "Проверь правильность данных"

                    else -> "Ошибка сервера: ${e.code()}"
                }

            } catch (e: Exception) {

                error = "Ошибка соединения"

            } finally {

                busy = false
            }
        }
    }

    RubyScreen {

        RubyHeader(
            title = when {

                !formOpen -> "Мои карточки"

                editingCard == null -> "Новая карточка"

                else -> "Редактирование"
            },

            onBack = {
                navigateBack()
            }
        )

        // Отображение ошибок
        error?.let {

            Text(
                text = it,
                color = RubyRed
            )
        }

        // Форма создания и редактирования
        if (formOpen) {

            PersonalCardForm(
                card = editingCard,
                busy = busy,

                onSave = { input ->

                    if (token.isNullOrBlank()) {

                        error = "Необходима авторизация"

                    } else {

                        val currentCard = editingCard

                        runRequest {

                            val request = PersonalCardRequest(input)

                            // Создание новой карточки
                            if (currentCard == null) {

                                val created =
                                    api.createPersonalCard(
                                        authorization = "Bearer $token",
                                        request = request
                                    )

                                cards = cards + created

                                // Редактирование существующей карточки
                            } else {

                                val updated =
                                    api.updatePersonalCard(
                                        id = currentCard.id,
                                        authorization = "Bearer $token",
                                        request = request
                                    )

                                cards = cards.map {

                                    if (it.id == updated.id) {
                                        updated
                                    } else {
                                        it
                                    }
                                }
                            }

                            formOpen = false
                            editingCard = null
                        }
                    }
                }
            )

            // Основной экран собственных карточек
        } else {

            RubyButton(
                text = "+ Создать карточку",

                onClick = {

                    if (!busy && !loading) {

                        editingCard = null
                        error = null
                        formOpen = true
                    }
                }
            )

            // Запуск собственного теста
            OutlinedButton(
                enabled = cards.isNotEmpty() &&
                        !loading && !busy,

                modifier = Modifier.fillMaxWidth(),

                onClick = {

                    quizCards = cards.toList()
                }
            ) {

                Text(
                    text = "Пройти мой тест",
                    color = RubyRed,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (loading) {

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

            } else {

                Text(
                    text = "Всего карточек: ${cards.size}",
                    color = RubyMuted
                )

                if (cards.isEmpty() && error == null) {

                    RubyCard {

                        Text(
                            text = "У тебя пока нет собственных карточек.",
                            color = RubyMuted
                        )
                    }
                }

                // Отображение списка карточек
                cards.forEach { card ->

                    key(card.id) {

                        RubyCard {

                            Text(
                                text = card.question,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = RubyInk
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = "Вариантов ответа: ${card.options.size}",
                                color = RubyMuted,
                                style = MaterialTheme.typography.bodySmall
                            )

                            // Просмотр содержимого карточки
                            if (expandedId == card.id) {

                                Spacer(Modifier.height(12.dp))

                                card.options.forEachIndexed { index, option ->

                                    Text(
                                        text = if (index in card.correctOptions)
                                            "✓ $option"
                                        else
                                            "• $option",

                                        color = if (
                                            index in card.correctOptions
                                        )
                                            RubyRed
                                        else
                                            RubyInk
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = card.explanation,
                                    color = RubyMuted
                                )
                            }

                            TextButton(
                                onClick = {

                                    expandedId =
                                        if (expandedId == card.id) {
                                            null
                                        } else {
                                            card.id
                                        }
                                }
                            ) {

                                Text(
                                    if (expandedId == card.id)
                                        "Скрыть"
                                    else
                                        "Посмотреть"
                                )
                            }

                            // Кнопки редактирования и удаления
                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                OutlinedButton(
                                    enabled = !busy,

                                    modifier = Modifier.weight(1f),

                                    onClick = {

                                        editingCard = card
                                        formOpen = true
                                        error = null
                                    }
                                ) {

                                    Text("Изменить")
                                }

                                OutlinedButton(
                                    enabled = !busy,

                                    modifier = Modifier.weight(1f),

                                    onClick = {

                                        deletingCard = card
                                    }
                                ) {

                                    Text(
                                        text = "Удалить",
                                        color = RubyRed
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    enabled = !busy,

                    modifier = Modifier.fillMaxWidth(),

                    onClick = {

                        reload++
                    }
                ) {

                    Text("Обновить список")
                }
            }
        }
    }

    // Диалог подтверждения удаления
    deletingCard?.let { card ->

        AlertDialog(

            onDismissRequest = {

                deletingCard = null
            },

            title = {

                Text("Удалить карточку?")
            },

            text = {

                Text(
                    "Карточка будет удалена без возможности восстановления."
                )
            },

            confirmButton = {

                TextButton(
                    enabled = !busy,

                    onClick = {

                        deletingCard = null

                        if (!token.isNullOrBlank()) {

                            runRequest {

                                val response = api.deletePersonalCard(
                                    id = card.id,
                                    authorization = "Bearer $token"
                                )

                                if (!response.isSuccessful) {

                                    throw HttpException(response)
                                }

                                cards = cards.filter {

                                    it.id != card.id
                                }
                            }
                        }
                    }
                ) {

                    Text(
                        text = "Удалить",
                        color = RubyRed
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        deletingCard = null
                    }
                ) {

                    Text("Отмена")
                }
            }
        )
    }
}

// Форма создания и редактирования карточки
@Composable
private fun PersonalCardForm(
    card: PersonalCardDto?,
    busy: Boolean,
    onSave: (PersonalCardInput) -> Unit
) {

    var question by remember(card?.id) {

        mutableStateOf(
            card?.question.orEmpty()
        )
    }

    var options by remember(card?.id) {

        mutableStateOf(
            card?.options ?: listOf("", "")
        )
    }

    var correctOptions by remember(card?.id) {

        mutableStateOf(
            card?.correctOptions?.toSet() ?: emptySet()
        )
    }

    var explanation by remember(card?.id) {

        mutableStateOf(
            card?.explanation.orEmpty()
        )
    }

    // Проверка заполненности формы
    val valid =
        question.isNotBlank() &&
                options.size >= 2 &&
                options.all { it.isNotBlank() } &&
                correctOptions.isNotEmpty() &&
                explanation.isNotBlank()

    RubyCard {

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedTextField(
                value = question,

                onValueChange = {

                    question = it
                },

                label = {

                    Text("Вопрос")
                },

                enabled = !busy,

                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Варианты ответа",
                fontWeight = FontWeight.Bold,
                color = RubyInk
            )

            Text(
                text = "Отметь правильные варианты галочками.",
                color = RubyMuted,
                style = MaterialTheme.typography.bodySmall
            )

            // Динамическое отображение вариантов ответа
            options.forEachIndexed { index, option ->

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Checkbox(
                        checked = index in correctOptions,

                        enabled = !busy,

                        colors = CheckboxDefaults.colors(
                            checkedColor = RubyRed
                        ),

                        onCheckedChange = { checked ->

                            correctOptions =
                                if (checked) {

                                    correctOptions + index

                                } else {

                                    correctOptions - index
                                }
                        }
                    )

                    OutlinedTextField(
                        value = option,

                        onValueChange = { value ->

                            options = options.mapIndexed { i, old ->

                                if (i == index) {
                                    value
                                } else {
                                    old
                                }
                            }
                        },

                        label = {

                            Text("Ответ ${index + 1}")
                        },

                        enabled = !busy,

                        modifier = Modifier.weight(1f)
                    )

                    // Удаление варианта ответа
                    TextButton(
                        enabled = options.size > 2 && !busy,

                        onClick = {

                            options = options.filterIndexed { i, _ ->

                                i != index
                            }

                            correctOptions = correctOptions
                                .filter { it != index }
                                .map {

                                    if (it > index) {
                                        it - 1
                                    } else {
                                        it
                                    }
                                }
                                .toSet()
                        }
                    ) {

                        Text(
                            text = "×",
                            color = RubyRed
                        )
                    }
                }
            }

            // Добавление нового варианта
            OutlinedButton(
                enabled = !busy,

                modifier = Modifier.fillMaxWidth(),

                onClick = {

                    options = options + ""
                }
            ) {

                Text("+ Добавить вариант")
            }

            OutlinedTextField(
                value = explanation,

                onValueChange = {

                    explanation = it
                },

                label = {

                    Text("Объяснение ответа")
                },

                enabled = !busy,

                minLines = 3,

                modifier = Modifier.fillMaxWidth()
            )

            // Сохранение карточки
            Button(
                enabled = valid && !busy,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = RubyRed
                ),

                onClick = {

                    onSave(
                        PersonalCardInput(
                            question = question.trim(),

                            options = options.map {
                                it.trim()
                            },

                            correctOptions = correctOptions.sorted(),

                            explanation = explanation.trim()
                        )
                    )
                }
            ) {

                Text(
                    if (busy)
                        "Сохранение..."
                    else
                        "Сохранить карточку"
                )
            }
        }
    }
}