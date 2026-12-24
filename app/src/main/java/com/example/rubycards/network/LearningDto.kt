package com.example.rubycards.network

import com.google.gson.annotations.SerializedName

data class TopicDto(
    val id: Int,
    val name: String,
    val description: String
)

data class CardDto(
    val id: Int,

    @SerializedName("topic_id")
    val topicId: Int,

    val question: String,
    val options: List<String>
)

data class CardAnswerDto(

    @SerializedName("correct_options")
    val correctOptions: List<Int>,

    @SerializedName("correct_answers")
    val correctAnswers: List<String>,

    val explanation: String
)
