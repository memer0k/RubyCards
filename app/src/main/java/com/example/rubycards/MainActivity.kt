package com.example.rubycards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.rubycards.ui.auth.LoginScreen
import com.example.rubycards.ui.auth.RegisterScreen
import com.example.rubycards.ui.blocks.BlockDetailScreen
import com.example.rubycards.ui.main.MainScreen
import com.example.rubycards.ui.profile.ProfileScreen
import com.example.rubycards.ui.settings.SettingsScreen
import com.example.rubycards.ui.personal.PersonalCardsScreen
import com.example.rubycards.ui.favorites.FavoritesScreen
import com.example.rubycards.ui.mistakes.MistakesScreen
import com.example.rubycards.ui.theme.RubyCardsTheme
import com.example.rubycards.utils.SessionManager

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            RubyCardsTheme {

                val isLoggedIn =
                    SessionManager.isLoggedIn(this)

                var currentScreen by remember {
                    mutableStateOf(
                        if (isLoggedIn) "main"
                        else "login"
                    )
                }

                var selectedBlockName by remember {
                    mutableStateOf("")
                }

                when (currentScreen) {

                    // Авторизация

                    "login" -> LoginScreen(

                        onNavigateToRegister = {
                            currentScreen = "register"
                        },

                        onLoginSuccess = {
                            currentScreen = "main"
                        }
                    )


                    // Регистрация

                    "register" -> RegisterScreen(

                        onNavigateToLogin = {
                            currentScreen = "login"
                        },

                        onRegisterSuccess = {
                            currentScreen = "main"
                        }
                    )


                    // Главный экран

                    "main" -> MainScreen(

                        onLogout = {

                            SessionManager.logout(this)

                            currentScreen = "login"
                        },

                        onProfileClick = {
                            currentScreen = "profile"
                        },

                        onSettingsClick = {
                            currentScreen = "settings"
                        },

                        onBlockClick = { blockName ->

                            when (blockName) {

                                "Мои карточки" -> {
                                    currentScreen = "personal_cards"
                                }

                                "Избранное" -> {
                                    currentScreen = "favorites"
                                }

                                "Работа над ошибками" -> {
                                    currentScreen = "mistakes"
                                }

                                else -> {

                                    selectedBlockName = blockName

                                    currentScreen = "block_detail"
                                }
                            }
                        }
                    )


                    // Профиль

                    "profile" -> ProfileScreen(

                        onBack = {
                            currentScreen = "main"
                        }
                    )


                    // Настройки

                    "settings" -> SettingsScreen(

                        onBack = {
                            currentScreen = "main"
                        },

                        onLogout = {

                            SessionManager.logout(this)

                            currentScreen = "login"
                        }
                    )


                    // Учебные разделы

                    "block_detail" -> BlockDetailScreen(

                        blockName = selectedBlockName,

                        onBack = {
                            currentScreen = "main"
                        }
                    )


                    // Личные карточки

                    "personal_cards" -> PersonalCardsScreen(

                        onBack = {
                            currentScreen = "main"
                        }
                    )


                    // Избранное

                    "favorites" -> FavoritesScreen(

                        onBack = {
                            currentScreen = "main"
                        }
                    )


                    // Работа над ошибками

                    "mistakes" -> MistakesScreen(

                        onBack = {
                            currentScreen = "main"
                        }
                    )
                }
            }
        }
    }
}