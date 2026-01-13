package com.rhyn.quizzy.db.repo

import com.rhyn.quizzy.database.QuizzyDB
import com.rhyn.quizzy.db.QrTokenQueries
import com.rhyn.quizzy.db.model.QrToken
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import com.rhyn.quizzy.db.Qr_Token as DbQrToken

class QrTokenRepository(
    private val db: QuizzyDB,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val queries: QrTokenQueries = db.qrTokenQueries

    private fun DbQrToken.toDomain(): QrToken = QrToken(
        id = id,
        activityId = activity_id,
        studentId = student_id,
        token = token,
        expiresAt = expires_at
    )

    suspend fun insertQrToken(qrToken: QrToken): Long = withContext(ioDispatcher) {
        queries.insertQrToken(
            activity_id = qrToken.activityId,
            student_id = qrToken.studentId,
            token = qrToken.token,
            expires_at = qrToken.expiresAt
        ).value as Long
    }

    suspend fun deleteQrToken(token: String) = withContext(ioDispatcher) {
        queries.deleteQrToken(token).value
    }

    suspend fun getQrToken(token: String): QrToken? = withContext(ioDispatcher) {
        queries.getQrToken(token).executeAsOneOrNull()?.toDomain()
    }

    fun getQrTokenFlow(token: String): Flow<QrToken?> = flow {
        emit(withContext(ioDispatcher) {
            queries.getQrToken(token).executeAsOneOrNull()?.toDomain()
        })
    }
}
