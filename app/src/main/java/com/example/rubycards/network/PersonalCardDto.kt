package com.example.rubycards.network

import com.google.gson.annotations.SerializedName

data class PersonalCardDto(
    val id: Int,
    val question: String,
    val options: List<String>,

    @SerializedName("correct_options")
    val correctOptions: List<Int>,

    val explanation: String
)

data class PersonalCardInput(
    val question: String,
    val options: List<String>,

    @SerializedName("correct_options")
    val correctOptions: List<Int>,

    val explanation: String
)

data class PersonalCardRequest(
    @SerializedName("personal_card")
    val personalCard: PersonalCardInput
)

data class PersonalAnswerResponse(
    val correct: Boolean,

    @SerializedName("correct_options")
    val correctOptions: List<Int>,

    val explanation: String
)