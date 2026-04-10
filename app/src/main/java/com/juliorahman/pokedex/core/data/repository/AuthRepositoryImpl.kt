package com.juliorahman.pokedex.core.data.repository

import com.juliorahman.pokedex.core.data.local.dao.UserDao
import com.juliorahman.pokedex.core.data.local.entity.UserEntity
import com.juliorahman.pokedex.core.domain.common.AuthValidationError
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.common.normalizeEmail
import com.juliorahman.pokedex.core.domain.model.User
import com.juliorahman.pokedex.core.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
) : AuthRepository {

    override suspend fun register(
        name: String,
        email: String,
        password: String,
    ): Result<User, AuthValidationError> {
        val normalizedEmail = normalizeEmail(email)
        val existing = userDao.getUserByEmail(normalizedEmail)
        if (existing != null) {
            return Result.Error(AuthValidationError.EMAIL_ALREADY_REGISTERED)
        }

        val entity = UserEntity(name = name.trim(), email = normalizedEmail, password = password)
        val id = userDao.insertUser(entity)

        return Result.Success(entity.copy(id = id).toUser())
    }

    override suspend fun login(
        email: String,
        password: String,
    ): Result<User, AuthValidationError> {
        val entity = userDao.getUserByEmailAndPassword(normalizeEmail(email), password)
            ?: return Result.Error(AuthValidationError.INVALID_CREDENTIALS)

        return Result.Success(entity.toUser())
    }

    private fun UserEntity.toUser() =
        User(
            id = id,
            name = name,
            email = email,
        )
}
