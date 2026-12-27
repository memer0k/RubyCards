package com.example.rubycards.ui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.example.rubycards.network.RetrofitClient
import com.example.rubycards.utils.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun FavoriteButton(
    cardId: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val token = SessionManager.getAuthToken(context)

    var isFavorite by remember(cardId) {
        mutableStateOf(false)
    }

    var loading by remember(cardId) {
        mutableStateOf(true)
    }

    var loaded by remember(cardId) {
        mutableStateOf(false)
    }

    var error by remember(cardId) {
        mutableStateOf<String?>(null)
    }

    var retry by remember(cardId) {
        mutableIntStateOf(0)
    }

    val api = RetrofitClient.apiService

    LaunchedEffect(cardId, token, retry) {
        loading = true
        error = null
        loaded = false

        try {
            if (token.isNullOrBlank()) {
                error = "Необходима авторизация"
            } else {
                val favorites = api.getFavorites(
                    "Bearer $token"
                )

                isFavorite = favorites.any {
                    it.id == cardId
                }

                loaded = true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = "Не удалось загрузить избранное"
        } finally {
            loading = false
        }
    }

    Column(modifier = modifier) {

        TextButton(
            enabled = !loading && !token.isNullOrBlank(),
            onClick = {
                if (!loaded) {
                    retry++
                } else {
                    loading = true
                    error = null

                    scope.launch {
                        try {
                            val response = if (isFavorite) {
                                api.removeFavorite(
                                    cardId,
                                    "Bearer $token"
                                )
                            } else {
                                api.addFavorite(
                                    cardId,
                                    "Bearer $token"
                                )
                            }

                            if (!response.isSuccessful) {
                                throw HttpException(response)
                            }

                            isFavorite = !isFavorite

                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            error = "Не удалось изменить избранное"
                        } finally {
                            loading = false
                        }
                    }
                }
            }
        ) {
            Text(
                text = when {
                    loading -> "..."
                    !loaded -> "Повторить"
                    isFavorite -> "★"
                    else -> "☆"
                },
                color = RubyRed,
                fontSize = if (loaded) 28.sp else 14.sp
            )
        }

        error?.let {
            Text(
                text = it,
                color = RubyRed,
                fontSize = 12.sp
            )
        }
    }
}