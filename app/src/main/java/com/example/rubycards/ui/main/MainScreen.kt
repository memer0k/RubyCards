package com.example.rubycards.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rubycards.ui.theme.*
import com.example.rubycards.utils.SessionManager


data class BlockItem(
    val id: Int,
    val title: String,
    val description: String
)


@Composable
fun MainScreen(
    onLogout: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBlockClick: (String) -> Unit
) {

    val context = LocalContext.current

    val userName = SessionManager
        .getUserName(context)
        .orEmpty()
        .ifBlank { "Друг" }


    val blocks = listOf(

        BlockItem(
            1,
            "Введение в Ruby",
            "Знакомство с языком и его особенностями"
        ),

        BlockItem(
            2,
            "Основы Ruby",
            "Переменные, методы, классы и объекты"
        ),

        BlockItem(
            3,
            "Работа с данными",
            "Массивы, хэши, файлы и базы данных"
        ),

        BlockItem(
            4,
            "Веб-разработка",
            "Rails, Sinatra и веб-приложения"
        ),

        BlockItem(
            5,
            "Практика",
            "Задания для самостоятельной работы"
        )
    )


    RubyScreen {

        // Верхняя панель

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = "RubyCards",

                color = RubyDeep,

                fontWeight = FontWeight.Bold,

                style = MaterialTheme
                    .typography.headlineSmall,

                modifier = Modifier.weight(1f)
            )


            Surface(
                shape = RoundedCornerShape(15.dp),

                color = RubySoft
            ) {

                IconButton(
                    onClick = onProfileClick
                ) {

                    Icon(
                        imageVector = Icons.Default.Person,

                        contentDescription = "Профиль",

                        tint = RubyRed
                    )
                }
            }


            Spacer(Modifier.width(8.dp))


            Surface(
                shape = RoundedCornerShape(15.dp),

                color = RubySoft
            ) {

                IconButton(
                    onClick = onSettingsClick
                ) {

                    Icon(
                        imageVector = Icons.Default.Settings,

                        contentDescription = "Настройки",

                        tint = RubyRed
                    )
                }
            }
        }


        // Приветствие

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(RubyRed, RubyDeep)
                    )
                )
                .padding(22.dp)
        ) {

            Text(
                text = "Привет, $userName!",

                color = Color.White,

                fontWeight = FontWeight.Bold,

                style = MaterialTheme
                    .typography.headlineSmall
            )


            Spacer(Modifier.height(8.dp))


            Text(
                text = "Выбери раздел и начни изучать Ruby в своём темпе.",

                color = Color.White.copy(alpha = 0.92f),

                style = MaterialTheme
                    .typography.bodyMedium
            )
        }


        // Быстрый доступ

        RubySectionTitle("Повторение")


        BlockCard(

            block = BlockItem(
                7,
                "Избранное",
                "Сохранённые карточки для повторения"
            ),

            onClick = {

                onBlockClick("Избранное")
            }
        )


        BlockCard(

            block = BlockItem(
                8,
                "Работа над ошибками",
                "Повтори вопросы с неправильными ответами"
            ),

            onClick = {

                onBlockClick("Работа над ошибками")
            }
        )


        // Основные учебные разделы

        RubySectionTitle("Учебные разделы")


        blocks.forEach { block ->

            BlockCard(

                block = block,

                onClick = {

                    onBlockClick(block.title)
                }
            )
        }


        // Личные карточки

        RubySectionTitle("Личное обучение")


        BlockCard(

            block = BlockItem(
                6,
                "Мои карточки",
                "Создавай собственные учебные вопросы"
            ),

            onClick = {

                onBlockClick("Мои карточки")
            }
        )


        // Выход из аккаунта

        TextButton(

            onClick = onLogout,

            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        ) {

            Text(
                text = "Выйти из аккаунта",

                color = RubyDeep,

                fontWeight = FontWeight.Medium
            )
        }
    }
}


@Composable
fun BlockCard(
    block: BlockItem,
    onClick: () -> Unit
) {

    Card(

        onClick = onClick,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

        border = BorderStroke(
            1.dp,
            RubyBorder
        ),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(
                        width = 5.dp,
                        height = 50.dp
                    )
                    .clip(RoundedCornerShape(4.dp))
                    .background(

                        if (
                            block.id == 1 ||
                            block.id == 7 ||
                            block.id == 8
                        )

                            RubyRed

                        else

                            RubySoft
                    )
            )


            Spacer(Modifier.width(14.dp))


            // Иконки дополнительных разделов

            when (block.id) {

                7 -> {

                    Icon(
                        imageVector = Icons.Default.Star,

                        contentDescription = null,

                        tint = Color(0xFFFFC107),

                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(Modifier.width(12.dp))
                }


                8 -> {

                    Icon(
                        imageVector = Icons.Default.Warning,

                        contentDescription = null,

                        tint = RubyRed,

                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(Modifier.width(12.dp))
                }
            }


            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = block.title,

                    color = RubyInk,

                    fontWeight = FontWeight.SemiBold,

                    style = MaterialTheme
                        .typography.titleMedium
                )


                Spacer(Modifier.height(4.dp))


                Text(
                    text = block.description,

                    color = RubyMuted,

                    style = MaterialTheme
                        .typography.bodySmall
                )
            }


            Spacer(Modifier.width(12.dp))


            Text(
                text = "›",

                color = RubyRed,

                style = MaterialTheme
                    .typography.headlineSmall
            )
        }
    }
}