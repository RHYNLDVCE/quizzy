package com.rhyn.quizzy.db.repo

import com.rhyn.quizzy.database.QuizzyDB
import com.rhyn.quizzy.db.Activity as DbActivity
import com.rhyn.quizzy.db.ActivityQueries
import com.rhyn.quizzy.db.ActivityStudentsQueries
import com.rhyn.quizzy.db.model.Activity
import com.rhyn.quizzy.db.model.Student
import com.rhyn.quizzy.db.Students as DbStudent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class ActivityStudentRepository(
    private val db: QuizzyDB,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val activityStudentQueries: ActivityStudentsQueries = db.activityStudentsQueries

    // ... (Keep existing toDomain and other methods) ...

    private fun DbStudent.toDomain(): Student = Student(
        id = id,
        firstName = first_name,
        lastName = last_name,
        yearlevel = yearlevel,
        department = department,
        course = course,
        birthdate = birthdate
    )

    private fun DbActivity.toDomain(): Activity = Activity(
        id = id,
        title = title,
        timeduration = timeduration,
        status = status,
        createdAt = created_at,
        updatedAt = updated_at
    )

    suspend fun addStudentToActivity(activityId: Long, studentId: Long): Long = withContext(ioDispatcher) {
        activityStudentQueries.addStudentToActivity(activityId, studentId)
        activityStudentQueries.getLastInsertActivityStudent().executeAsOne()
    }

    suspend fun removeStudentFromActivity(activityId: Long, studentId: Long) = withContext(ioDispatcher) {
        activityStudentQueries.removeStudentFromActivity(activityId, studentId)
    }

    fun getStudentsByActivity(activityId: Long): Flow<List<Student>> = flow {
        emit(withContext(ioDispatcher) {
            activityStudentQueries.getStudentsByActivity(activityId).executeAsList().map { it.toDomain() }
        })
    }

    fun getActivitiesByStudent(studentId: Long): Flow<List<Activity>> = flow {
        emit(withContext(ioDispatcher) {
            activityStudentQueries.getActivitiesByStudent(studentId).executeAsList().map { it.toDomain() }
        })
    }

    suspend fun getActivityStudentMap(activityId: Long): Map<Long, Long> = withContext(ioDispatcher) {
        activityStudentQueries.getActivityStudentMap(activityId).executeAsList()
            .associate { it.student_id to it.id }
    }

    // NEW: Function to get the enrollment ID
    suspend fun getEnrollmentId(activityId: Long, studentId: Long): Long? = withContext(ioDispatcher) {
        activityStudentQueries.getEnrollmentId(activityId, studentId).executeAsOneOrNull()
    }
}