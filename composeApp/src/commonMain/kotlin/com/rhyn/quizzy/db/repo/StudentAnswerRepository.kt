package com.rhyn.quizzy.db.repo

import com.rhyn.quizzy.database.QuizzyDB
import com.rhyn.quizzy.db.StudentAnswerQueries
import com.rhyn.quizzy.db.model.StudentAnswer
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import com.rhyn.quizzy.db.Student_Answer as DbStudentAnswer

class StudentAnswerRepository(
    private val db: QuizzyDB,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val queries: StudentAnswerQueries = db.studentAnswerQueries

    private fun DbStudentAnswer.toDomain(): StudentAnswer = StudentAnswer(
        id = id,
        studentActivityResultId = student_activity_result_id,
        questionId = question_id,
        selectedOption = selected_option
    )

    // FIX: Added .value to extract the Long from QueryResult<Long>
    suspend fun addStudentAnswer(answer: StudentAnswer): Long = withContext(ioDispatcher) {
        queries.addStudentAnswer(
            student_activity_result_id = answer.studentActivityResultId,
            question_id = answer.questionId,
            selected_option = answer.selectedOption
        ).executeAsOne() // Use executeAsOne() to get the single ID Long
    }
    suspend fun updateStudentAnswer(answer: StudentAnswer) = withContext(ioDispatcher) {
        queries.updateStudentAnswer(
            selected_option = answer.selectedOption,
            student_activity_result_id = answer.studentActivityResultId,
            question_id = answer.questionId
        )
    }

    suspend fun deleteStudentAnswer(studentActivityResultId: Long, questionId: Long) = withContext(ioDispatcher) {
        queries.deleteStudentAnswer(studentActivityResultId, questionId)
    }

    fun getAllStudentAnswers(): Flow<List<StudentAnswer>> = flow {
        emit(withContext(ioDispatcher) {
            queries.getAllStudentAnswers().executeAsList().map { it.toDomain() }
        })
    }

    fun getStudentAnswersByResult(studentActivityResultId: Long): Flow<List<StudentAnswer>> = flow {
        emit(withContext(ioDispatcher) {
            queries.getStudentAnswersByResult(studentActivityResultId).executeAsList().map { it.toDomain() }
        })
    }

    fun getStudentAnswersByQuestion(questionId: Long): Flow<List<StudentAnswer>> = flow {
        emit(withContext(ioDispatcher) {
            queries.getStudentAnswersByQuestion(questionId).executeAsList().map { it.toDomain() }
        })
    }

    suspend fun countCorrectAnswersByResult(studentActivityResultId: Long): Long = withContext(ioDispatcher) {
        queries.countCorrectAnswersByResult(studentActivityResultId).executeAsOne()
    }
}