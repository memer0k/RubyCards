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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.rubycards.ui.theme.*

private data class PracticeQuestion(
    val question: String,
    val answers: List<String>,
    val correctIndexes: Set<Int>,
    val explanation: String
)

private fun questionsFor(blockName: String): List<PracticeQuestion> {

    val introduction = listOf(
        PracticeQuestion(
            "Что такое Ruby?",
            listOf(
                "Язык разметки",
                "Объектно-ориентированный язык",
                "Система управления базами данных"
            ),
            setOf(1),
            "Ruby — динамический объектно-ориентированный язык программирования."
        ),
        PracticeQuestion(
            "Какие методы используются для вывода данных?",
            listOf("puts", "gets", "print", "input"),
            setOf(0, 2),
            "Методы puts и print выводят данные на экран."
        ),
        PracticeQuestion(
            "Как начинается однострочный комментарий?",
            listOf("//", "<!--", "#"),
            setOf(2),
            "Символ # начинает однострочный комментарий."
        )
    )

    val basics = listOf(
        PracticeQuestion(
            "Какое слово используется для объявления метода?",
            listOf("func", "def", "method"),
            setOf(1),
            "Методы в Ruby объявляются с помощью def."
        ),
        PracticeQuestion(
            "Какие значения считаются ложными в Ruby?",
            listOf("nil", "false", "0", "Пустая строка"),
            setOf(0, 1),
            "Только nil и false считаются ложными."
        ),
        PracticeQuestion(
            "Какой оператор проверяет равенство?",
            listOf("=", "==", "!="),
            setOf(1),
            "Оператор == сравнивает два значения."
        )
    )

    val data = listOf(
        PracticeQuestion(
            "Как можно создать пустой массив?",
            listOf("[]", "Array.new", "{}", "nil"),
            setOf(0, 1),
            "Массив создаётся через [] или Array.new."
        ),
        PracticeQuestion(
            "Какие методы добавляют элементы в массив?",
            listOf("push", "<<", "pop", "clear"),
            setOf(0, 1),
            "Методы push и << добавляют элементы в конец массива."
        ),
        PracticeQuestion(
            "С какого индекса начинается массив?",
            listOf("0", "1", "-1"),
            setOf(0),
            "Индексация массивов начинается с нуля."
        )
    )

    val web = listOf(
        PracticeQuestion(
            "Какие веб-фреймворки написаны на Ruby?",
            listOf("Ruby on Rails", "Django", "Sinatra", "Express"),
            setOf(0, 2),
            "Rails и Sinatra — веб-фреймворки для Ruby."
        ),
        PracticeQuestion(
            "Какой компонент MVC отвечает за данные?",
            listOf("Model", "View", "Controller"),
            setOf(0),
            "Model отвечает за данные и бизнес-логику."
        ),
        PracticeQuestion(
            "Какие HTTP-методы используются для обновления ресурса?",
            listOf("GET", "PUT", "PATCH", "DELETE"),
            setOf(1, 2),
            "PUT и PATCH используются для обновления ресурсов."
        )
    )

    return when (blockName) {
        "Основы Ruby" -> basics
        "Работа с данными" -> data
        "Веб-разработка" -> web
        "Практика" -> introduction + basics + data + web
        else -> introduction
    }
}

@Composable
fun PracticeContent(blockName: String) {

    val questions = remember(blockName) {
        questionsFor(blockName)
    }

    var mode by rememberSaveable(blockName) {
        mutableStateOf(0)
    }

    var cardIndex by rememberSaveable(blockName) {
        mutableStateOf(0)
    }

    var revealed by rememberSaveable(blockName) {
        mutableStateOf(false)
    }

    var questionIndex by rememberSaveable(blockName) {
        mutableStateOf(0)
    }

    var selected by rememberSaveable(blockName) {
        mutableStateOf(arrayListOf<Int>())
    }

    var checked by rememberSaveable(blockName) {
        mutableStateOf(false)
    }

    var correctCount by rememberSaveable(blockName) {
        mutableStateOf(0)
    }

    var finished by rememberSaveable(blockName) {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModeButton(
                "Карточки",
                mode == 0,
                Modifier.weight(1f)
            ) {
                mode = 0
            }

            ModeButton(
                "Тест",
                mode == 1,
                Modifier.weight(1f)
            ) {
                mode = 1
            }
        }

        if (mode == 0) {

            val item = questions[cardIndex]

            ProgressLabel(
                "Карточка ${cardIndex + 1} из ${questions.size}",
                cardIndex + 1,
                questions.size
            )

            RubyCard {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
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

                                item.correctIndexes.sorted().forEach { index ->
                                    Text(
                                        text = "• ${item.answers[index]}",
                                        fontWeight = FontWeight.Medium,
                                        color = RubyInk
                                    )
                                }

                                Text(
                                    text = item.explanation,
                                    color = RubyMuted
                                )
                            }
                        }

                    } else {
                        Text(
                            text = "Попробуй ответить самостоятельно, прежде чем посмотреть ответ.",
                            color = RubyMuted
                        )
                    }
                }
            }

            RubyButton(
                text = if (revealed) {
                    "Скрыть ответ"
                } else {
                    "Показать ответ"
                },
                onClick = {
                    revealed = !revealed
                }
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedButton(
                    onClick = {
                        cardIndex--
                        revealed = false
                    },
                    enabled = cardIndex > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Назад")
                }

                OutlinedButton(
                    onClick = {
                        cardIndex = (cardIndex + 1) % questions.size
                        revealed = false
                    },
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
                        fontWeight = FontWeight.Bold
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

                    Text(
                        text = if (correctCount == questions.size) {
                            "Отличная работа!"
                        } else {
                            "Повтори карточки и попробуй ещё раз."
                        },
                        textAlign = TextAlign.Center
                    )
                }
            }

            RubyButton(
                text = "Пройти ещё раз",
                onClick = {
                    questionIndex = 0
                    selected = arrayListOf()
                    checked = false
                    correctCount = 0
                    finished = false
                }
            )

            OutlinedButton(
                onClick = { mode = 0 },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Вернуться к карточкам")
            }

        } else {

            val item = questions[questionIndex]
            val isCorrect = selected.toSet() == item.correctIndexes

            ProgressLabel(
                "Вопрос ${questionIndex + 1} из ${questions.size}",
                questionIndex + 1,
                questions.size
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

                    item.answers.forEachIndexed { index, answer ->

                        AnswerOption(
                            answer = answer,
                            selected = index in selected,
                            correct = checked &&
                                    index in item.correctIndexes,
                            wrong = checked &&
                                    index in selected &&
                                    index !in item.correctIndexes,
                            enabled = !checked,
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
                            text = item.explanation,
                            color = RubyMuted
                        )
                    }
                }
            }

            Button(
                enabled = selected.isNotEmpty(),
                onClick = {

                    if (!checked) {

                        if (isCorrect) {
                            correctCount++
                        }

                        checked = true

                    } else if (questionIndex == questions.lastIndex) {

                        finished = true

                    } else {

                        questionIndex++
                        selected = arrayListOf()
                        checked = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = when {
                        !checked -> "Проверить ответ"
                        questionIndex == questions.lastIndex ->
                            "Посмотреть результат"
                        else -> "Следующий вопрос"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ModeButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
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
        border = BorderStroke(1.dp, borderColor)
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