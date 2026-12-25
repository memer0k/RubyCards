package com.example.rubycards.network

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject

data class LeaderboardUser(
    val id: Int,
    val name: String,

    @SerializedName("learned_cards")
    val learnedCards: Int,

    val progress: Int
)

data class LeaderboardData(
    @SerializedName("total_cards")
    val totalCards: Int,

    val users: List<LeaderboardUser>
)

sealed class LeaderboardEvent {

    data class Data(
        val leaderboard: LeaderboardData
    ) : LeaderboardEvent()

    data class Error(
        val message: String
    ) : LeaderboardEvent()
}

object LeaderboardSocket {

    private val client = OkHttpClient()
    private val gson = Gson()

    private const val URL =
        "ws://10.0.2.2:3000/cable"

    fun observe(token: String): Flow<LeaderboardEvent> =
        callbackFlow {

            val identifier = JSONObject()
                .put("channel", "LeaderboardChannel")
                .toString()

            val request = Request.Builder()
                .url(URL)
                .header("Authorization", "Bearer $token")
                .header("Origin", "http://10.0.2.2:3000")
                .header(
                    "Sec-WebSocket-Protocol",
                    "actioncable-v1-json"
                )
                .build()

            val socket = client.newWebSocket(
                request,

                object : WebSocketListener() {

                    override fun onMessage(
                        webSocket: WebSocket,
                        text: String
                    ) {

                        try {

                            val json = JSONObject(text)

                            when (json.optString("type")) {

                                "welcome" -> {

                                    val subscription = JSONObject()
                                        .put("command", "subscribe")
                                        .put("identifier", identifier)

                                    webSocket.send(
                                        subscription.toString()
                                    )
                                }

                                "ping" -> Unit

                                "confirm_subscription" -> Unit

                                "reject_subscription",
                                "disconnect" -> {

                                    trySend(
                                        LeaderboardEvent.Error(
                                            "Подключение отклонено"
                                        )
                                    )

                                    close()
                                }

                                else -> {

                                    val message =
                                        json.optJSONObject("message")

                                    if (
                                        message != null &&
                                        message.has("users")
                                    ) {

                                        val data = gson.fromJson(
                                            message.toString(),
                                            LeaderboardData::class.java
                                        )

                                        trySend(
                                            LeaderboardEvent.Data(data)
                                        )
                                    }
                                }
                            }

                        } catch (e: Exception) {

                            trySend(
                                LeaderboardEvent.Error(
                                    "Ошибка обработки данных"
                                )
                            )

                            close()
                        }
                    }

                    override fun onFailure(
                        webSocket: WebSocket,
                        t: Throwable,
                        response: Response?
                    ) {

                        trySend(
                            LeaderboardEvent.Error(
                                "Не удалось подключиться к серверу"
                            )
                        )

                        close()
                    }

                    override fun onClosing(
                        webSocket: WebSocket,
                        code: Int,
                        reason: String
                    ) {

                        webSocket.close(code, reason)
                    }

                    override fun onClosed(
                        webSocket: WebSocket,
                        code: Int,
                        reason: String
                    ) {

                        trySend(
                            LeaderboardEvent.Error(
                                "Соединение закрыто"
                            )
                        )

                        close()
                    }
                }
            )

            awaitClose {
                socket.cancel()
            }
        }
}