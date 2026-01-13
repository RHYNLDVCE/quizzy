package com.rhyn.quizzy.db.repo

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import com.rhyn.quizzy.db.helper.DatabaseHelper
import com.rhyn.quizzy.db.model.Admin as DomainAdmin
import com.rhyn.quizzy.db.Admin as SqlDelightAdmin

class AdminRepository(private val dbHelper: DatabaseHelper) {

    suspend fun insertAdmin(admin: DomainAdmin): Long = withContext(Dispatchers.IO) {
        dbHelper.query {
            adminQueries.insertAdmin(
                username = admin.username,
                password_hash = admin.passwordHash,
                fullname = admin.fullName
            )
            adminQueries.lastInsertRowId().executeAsOne()
        }
    }

    suspend fun updateAdmin(id: Long, username: String, fullName: String, passwordHash: String?) = withContext(Dispatchers.IO) {
        dbHelper.query {
            if (passwordHash != null) {
                adminQueries.updateAdminWithPassword(
                    username = username,
                    fullname = fullName,
                    password_hash = passwordHash,
                    id = id
                )
            } else {
                adminQueries.updateAdminInfo(
                    username = username,
                    fullname = fullName,
                    id = id
                )
            }
        }
    }

    suspend fun deleteAdminById(id: Long): Boolean = withContext(Dispatchers.IO) {
        dbHelper.query {
            adminQueries.deleteAdmin(id)
            true
        }
    }

    suspend fun getByUsername(username: String): DomainAdmin? = withContext(Dispatchers.IO) {
        dbHelper.query {
            adminQueries.selectAdminByUsername(username)
                .executeAsOneOrNull()
                ?.toDomain()
        }
    }

    fun getAllAdmins(): Flow<List<DomainAdmin>> = flow {
        emit(dbHelper.query {
            adminQueries.selectAllAdmin()
                .executeAsList()
                .map { it.toDomain() }
        })
    }
}

private fun SqlDelightAdmin.toDomain() = DomainAdmin(
    id = id,
    username = username,
    passwordHash = password_hash,
    fullName = fullname
)