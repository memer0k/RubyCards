package com.example.rubycards.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @GET("/topics")
    suspend fun getTopics(): List<TopicDto>

    @GET("/topics/{topicId}/cards")
    suspend fun getTopicCards(
        @Path("topicId") topicId: Int
    ): List<CardDto>

    @GET("/cards")
    suspend fun getAllCards(): List<CardDto>

    @GET("/cards/{cardId}/answer")
    suspend fun getCardAnswer(
        @Path("cardId") cardId: Int
    ): CardAnswerDto
}