package com.rhyn.quizzy.db.helper

import com.rhyn.quizzy.database.QuizzyDB
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class DatabaseHelper(
    private val db: QuizzyDB,
    private val ioDispatcher: CoroutineDispatcher
) {

    suspend fun <T> query(block: QuizzyDB.() -> T): T {
        return withContext(ioDispatcher) {
            block(db)
        }
    }
}