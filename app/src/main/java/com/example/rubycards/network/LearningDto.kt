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

data class SubmitAnswerRequest(

    @SerializedName("selected_options")
    val selectedOptions: List<Int>
)

data class SubmitAnswerResponse(

    @SerializedName("result_id")
    val resultId: Int,

    val correct: Boolean,

    @SerializedName("correct_options")
    val correctOptions: List<Int>,

    val explanation: String
)

data class ProgressDto(

    @SerializedName("total_cards")
    val totalCards: Int,

    @SerializedName("learned_cards")
    val learnedCards: Int,

    @SerializedName("total_answers")
    val totalAnswers: Int,

    @SerializedName("correct_answers")
    val correctAnswers: Int,

    val accuracy: Int,
    val progress: Int,
    val topics: List<TopicProgressDto>
)

data class TopicProgressDto(
    val id: Int,
    val name: String,

    @SerializedName("total_cards")
    val totalCards: Int,

    val progress: Int
)