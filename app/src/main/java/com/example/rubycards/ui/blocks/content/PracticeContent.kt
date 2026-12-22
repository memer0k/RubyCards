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
    val correctIndex: Int,
    val explanation: String
)

private fun questionsFor(
    blockName: String
): List<PracticeQuestion> {

    val introduction = listOf(
        PracticeQuestion(
            "Что такое Ruby?",
            listOf(
                "Язык разметки",
                "Динамический объектно-ориентированный язык",
                "Система управления базами данных"
            ),
            1,
            "Ruby — динамический язык программирования."
        ),
        PracticeQuestion(
            "Какая команда выводит строку в Ruby?",
            listOf("puts", "input", "echo"),
            0,
            "Метод puts выводит значение и добавляет перевод строки."
        ),
        PracticeQuestion(
            "Как начинается однострочный комментарий?",
            listOf("//", "<!--", "#"),
            2,
            "Символ # начинает однострочный комментарий."
        )
    )

    val basics = listOf(
        PracticeQuestion(
            "Как начинается определение метода?",
            listOf("function", "def", "method"),
            1,
            "Метод объявляется с помощью def и завершается end."
        ),
        PracticeQuestion(
            "Как обозначается отсутствие значения?",
            listOf("nil", "false", "void"),
            0,
            "nil представляет отсутствие значения."
        ),
        PracticeQuestion(
            "Какой оператор проверяет равенство?",
            listOf("=", "!=", "=="),
            2,
            "Оператор == сравнивает значения."
        )
    )

    val data = listOf(
        PracticeQuestion(
            "Как создать пустой массив?",
            listOf("{}", "[]", "()"),
            1,
            "Квадратные скобки используются для создания массива."
        ),
        PracticeQuestion(
            "Как называется коллекция пар ключ — значение?",
            listOf("Hash", "String", "Integer"),
            0,
            "Hash хранит значения, доступные по ключу."
        ),
        PracticeQuestion(
            "Какой индекс имеет первый элемент массива?",
            listOf("1", "-1", "0"),
            2,
            "Индексация начинается с нуля."
        )
    )

    val web = listOf(
        PracticeQuestion(
            "Что такое Ruby on Rails?",
            listOf(
                "База данных",
                "Веб-фреймворк",
                "Мобильный редактор"
            ),
            1,
            "Rails — фреймворк для создания веб-приложений и API."
        ),
        PracticeQuestion(
            "Что отвечает за бизнес-логику в MVC?",
            listOf("Model", "View", "Controller"),
            0,
            "Модель отвечает за данные и бизнес-логику."
        ),
        PracticeQuestion(
            "Какой HTTP-метод используют для создания записи?",
            listOf("GET", "DELETE", "POST"),
            2,
            "POST часто используется для создания ресурсов."
        )
    )

    return when (blockName) {
        "Основы Ruby" -> basics
        "Работа с данными" -> data
        "Веб-разработка" -> web

        "Практика" -> listOf(
            introduction[0],
            basics[0],
            data[0],
            web[1],
            introduction[2]
        )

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
        mutableStateOf(-1)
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

        // Переключение режимов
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

        // Режим карточек
        if (mode == 0) {

            val item = questions[cardIndex]

            ProgressLabel(
                "Карточка ${cardIndex + 1} из ${questions.size}",
                cardIndex + 1,
                questions.size
            )

            RubyCard {
                Text(
                    "Вопрос",
                    color = RubyMuted,
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    item.question,
                    color = RubyInk,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(Modifier.height(24.dp))

                if (revealed) {
                    Surface(
                        color = RubySoft,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                item.answers[item.correctIndex],
                                color = RubyDeep,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                item.explanation,
                                color = RubyInk,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    Text(
                        "Попробуй ответить самостоятельно, затем открой ответ.",
                        color = RubyMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            RubyButton(
                text = if (revealed) {
                    "Скрыть ответ"
                } else {
                    "Показать ответ"
                },
                onClick = { revealed = !revealed }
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
                        if (cardIndex == questions.lastIndex) {
                            "Сначала"
                        } else {
                            "Далее"
                        }
                    )
                }
            }

            // Результаты тестирования
        } else if (finished) {

            RubyCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Тест завершён",
                        fontWeight = FontWeight.Bold,
                        color = RubyInk,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        "$correctCount / ${questions.size}",
                        fontWeight = FontWeight.Bold,
                        color = RubyRed,
                        style = MaterialTheme.typography.displayMedium
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "Правильных ответов",
                        color = RubyMuted
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        if (correctCount == questions.size) {
                            "Отличная работа!"
                        } else {
                            "Повтори карточки и попробуй ещё раз."
                        },
                        color = RubyInk,
                        textAlign = TextAlign.Center
                    )
                }
            }

            RubyButton(
                text = "Пройти ещё раз",
                onClick = {
                    questionIndex = 0
                    selected = -1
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

            // Режим тестирования
        } else {

            val item = questions[questionIndex]

            ProgressLabel(
                "Вопрос ${questionIndex + 1} из ${questions.size}",
                questionIndex + 1,
                questions.size
            )

            RubyCard {
                Text(
                    item.question,
                    color = RubyInk,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(16.dp))

                item.answers.forEachIndexed { index, answer ->

                    val correct =
                        checked && index == item.correctIndex

                    val wrong =
                        checked &&
                                index == selected &&
                                index != item.correctIndex

                    AnswerOption(
                        answer = answer,
                        selected = selected == index,
                        correct = correct,
                        wrong = wrong,
                        enabled = !checked,
                        onClick = {
                            selected = index
                        }
                    )

                    if (index != item.answers.lastIndex) {
                        Spacer(Modifier.height(10.dp))
                    }
                }

                if (checked) {
                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = if (selected == item.correctIndex) {
                            "Правильно!"
                        } else {
                            "Неверный ответ"
                        },
                        color = if (selected == item.correctIndex) {
                            Color(0xFF277447)
                        } else {
                            RubyRed
                        },
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        item.explanation,
                        color = RubyMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Button(
                enabled = selected >= 0,
                onClick = {
                    if (!checked) {
                        if (selected == item.correctIndex) {
                            correctCount++
                        }
                        checked = true

                    } else if (
                        questionIndex == questions.lastIndex
                    ) {
                        finished = true

                    } else {
                        questionIndex++
                        selected = -1
                        checked = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (!checked) {
                        "Проверить ответ"
                    } else if (
                        questionIndex == questions.lastIndex
                    ) {
                        "Посмотреть результат"
                    } else {
                        "Следующий вопрос"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

// Переключатель режимов
@Composable
private fun ModeButton(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) RubySoft else Color.White,
        border = BorderStroke(
            1.dp,
            if (selected) RubyRed else RubyBorder
        )
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(vertical = 12.dp),
            color = if (selected) RubyDeep else RubyMuted,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

// Индикатор прохождения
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
            label,
            color = RubyMuted,
            style = MaterialTheme.typography.labelLarge
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(RubySoft)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(current.toFloat() / total)
                    .fillMaxHeight()
                    .background(RubyRed)
            )
        }
    }
}

// Компонент варианта ответа
@Composable
private fun AnswerOption(
    answer: String,
    selected: Boolean,
    correct: Boolean,
    wrong: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        correct -> Color(0xFF277447)
        wrong || selected -> RubyRed
        else -> RubyBorder
    }

    val surfaceColor = when {
        correct -> Color(0xFFE7F4EB)
        wrong || selected -> RubySoft
        else -> Color.White
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(1.dp, borderColor),
        color = surfaceColor
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
                enabled = enabled
            )

            Spacer(Modifier.width(12.dp))

            Text(
                answer,
                color = RubyInk,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )

            if (correct) {
                Text(
                    "✓",
                    color = borderColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}