package com.rhyn.quizzy.client.model

data class College(
    val name: String,
    val acronym: String,
    val courses: List<Course>
)