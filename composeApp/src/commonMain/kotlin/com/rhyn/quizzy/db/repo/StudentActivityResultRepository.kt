package com.rhyn.quizzy.db.repo

import com.rhyn.quizzy.database.QuizzyDB
import com.rhyn.quizzy.db.StudentActivityResultQueries
import com.rhyn.quizzy.db.model.StudentActivityResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import com.rhyn.quizzy.db.Student_Activity_Results as DbStudentActivityResult

class StudentActivityResultRepository(
    private val db: QuizzyDB,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val queries: StudentActivityResultQueries = db.studentActivityResultQueries

    private fun DbStudentActivityResult.toDomain(): StudentActivityResult = StudentActivityResult(
        id = id,
        activityStudentId = activity_student_id,
        score = score?.toInt(),
        startedAt = started_at,
        completedAt = completed_at
    )

    // FIX: Added .value to extract the Long from QueryResult<Long>
    suspend fun addStudentActivityResult(result: StudentActivityResult): Long = withContext(ioDispatcher) {
        // .value gets the ID returned by RETURNING id
        queries.addStudentActivityResult(
            activity_student_id = result.activityStudentId,
            score = result.score?.toLong(),
            started_at = result.startedAt,
            completed_at = result.completedAt
        ).executeAsOne() // Use executeAsOne() to get the single ID Long
    }

    suspend fun updateStudentActivityResult(result: StudentActivityResult) = withContext(ioDispatcher) {
        queries.updateStudentActivityResult(
            score = result.score?.toLong(),
            completed_at = result.completedAt,
            id = result.id
        )
    }

    suspend fun deleteStudentActivityResult(id: Long) = withContext(ioDispatcher) {
        queries.deleteStudentActivityResult(id)
    }

    suspend fun getStudentActivityResultById(id: Long): StudentActivityResult? = withContext(ioDispatcher) {
        queries.getStudentActivityResultById(id).executeAsOneOrNull()?.toDomain()
    }

    fun getAllStudentActivityResults(): Flow<List<StudentActivityResult>> = flow {
        emit(withContext(ioDispatcher) {
            queries.getAllStudentActivityResults().executeAsList().map { it.toDomain() }
        })
    }

    fun getStudentActivityResultsByEnrollment(activityStudentId: Long): Flow<List<StudentActivityResult>> = flow {
        emit(withContext(ioDispatcher) {
            queries.getStudentActivityResultsByEnrollment(activityStudentId).executeAsList().map { it.toDomain() }
        })
    }

    fun getResultsByActivityId(activityId: Long): Flow<List<StudentActivityResult>> = flow {
        emit(withContext(ioDispatcher) {
            queries.getResultsByActivityId(activityId).executeAsList().map { it.toDomain() }
        })
    }

    suspend fun countStudentActivityResults(): Long = withContext(ioDispatcher) {
        queries.countStudentActivityResults().executeAsOne()
    }
}