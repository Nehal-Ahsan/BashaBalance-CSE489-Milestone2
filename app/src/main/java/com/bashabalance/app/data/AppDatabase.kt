package com.bashabalance.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction

@Database(
    entities = [UserEntity::class, RoommateEntity::class, MealSessionEntity::class,
        MealAttendanceEntity::class, ExpenseEntity::class, ExpenseShareEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun users(): UserDao
    abstract fun roommates(): RoommateDao
    abstract fun meals(): MealDao
    abstract fun expenses(): ExpenseDao

    suspend fun saveMeal(session: MealSessionEntity, attendance: List<Pair<Long, Boolean>>) {
        withTransaction {
            val existing = meals().find(session.ownerId, session.day, session.mealType)
            val sessionId = if (existing == null) {
                meals().insertSession(session)
            } else {
                meals().updateSession(session.copy(id = existing.id))
                existing.id
            }
            meals().deleteAttendance(sessionId)
            meals().insertAttendance(attendance.map { (memberId, present) ->
                MealAttendanceEntity(sessionId, memberId, present)
            })
        }
    }

    suspend fun saveExpense(expense: ExpenseEntity, shares: List<Triple<Long, Long, Int>>) {
        withTransaction {
            val expenseId = expenses().insert(expense)
            expenses().insertShares(shares.map { (memberId, paisa, days) ->
                ExpenseShareEntity(expenseId, memberId, paisa, days)
            })
        }
    }

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext,
                AppDatabase::class.java, "bashabalance.db")
                .build().also { INSTANCE = it }
        }
    }
}
