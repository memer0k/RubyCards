package com.example.rubycards.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.DELETE
import retrofit2.http.Path
import retrofit2.http.Header

interface ApiService {

    // Авторизация и регистрация

    @POST("/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>


    // Учебные темы

    @GET("/topics")
    suspend fun getTopics(): List<TopicDto>

    @GET("/topics/{topicId}/cards")
    suspend fun getTopicCards(
        @Path("topicId") topicId: Int
    ): List<CardDto>


    // Учебные карточки

    @GET("/cards")
    suspend fun getAllCards(): List<CardDto>

    @GET("/cards/{cardId}/answer")
    suspend fun getCardAnswer(
        @Path("cardId") cardId: Int
    ): CardAnswerDto

    @POST("/cards/{cardId}/submit_answer")
    suspend fun submitAnswer(
        @Path("cardId") cardId: Int,
        @Header("Authorization") authorization: String,
        @Body request: SubmitAnswerRequest
    ): SubmitAnswerResponse


    // Прогресс пользователя

    @GET("/progress")
    suspend fun getProgress(
        @Header("Authorization") authorization: String
    ): ProgressDto


    // Личные карточки

    @GET("/personal_cards")
    suspend fun getPersonalCards(
        @Header("Authorization") authorization: String
    ): List<PersonalCardDto>

    @GET("/personal_cards/{id}")
    suspend fun getPersonalCard(
        @Path("id") id: Int,
        @Header("Authorization") authorization: String
    ): PersonalCardDto

    @POST("/personal_cards")
    suspend fun createPersonalCard(
        @Header("Authorization") authorization: String,
        @Body request: PersonalCardRequest
    ): PersonalCardDto

    @PATCH("/personal_cards/{id}")
    suspend fun updatePersonalCard(
        @Path("id") id: Int,
        @Header("Authorization") authorization: String,
        @Body request: PersonalCardRequest
    ): PersonalCardDto

    @DELETE("/personal_cards/{id}")
    suspend fun deletePersonalCard(
        @Path("id") id: Int,
        @Header("Authorization") authorization: String
    ): Response<Unit>

    @POST("/personal_cards/{id}/submit_answer")
    suspend fun submitPersonalAnswer(
        @Path("id") id: Int,
        @Header("Authorization") authorization: String,
        @Body request: SubmitAnswerRequest
    ): PersonalAnswerResponse


    // Избранные карточки

    @GET("/favorites")
    suspend fun getFavorites(
        @Header("Authorization") authorization: String
    ): List<CardDto>

    @POST("/favorites/{cardId}")
    suspend fun addFavorite(
        @Path("cardId") cardId: Int,
        @Header("Authorization") authorization: String
    ): Response<Unit>

    @DELETE("/favorites/{cardId}")
    suspend fun removeFavorite(
        @Path("cardId") cardId: Int,
        @Header("Authorization") authorization: String
    ): Response<Unit>


    // Работа над ошибками

    @GET("/mistakes")
    suspend fun getMistakes(
        @Header("Authorization") authorization: String
    ): List<CardDto>
}