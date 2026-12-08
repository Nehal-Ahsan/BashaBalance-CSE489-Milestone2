package com.bashabalance.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface UserDao {
    @Insert suspend fun insert(user: UserEntity): Long
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun byEmail(email: String): UserEntity?
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun byId(id: Long): UserEntity?
}

@Dao
interface RoommateDao {
    @Insert suspend fun insert(member: RoommateEntity): Long
    @Update suspend fun update(member: RoommateEntity)
    @Query("SELECT * FROM roommates WHERE ownerId = :ownerId ORDER BY active DESC, name COLLATE NOCASE")
    suspend fun all(ownerId: Long): List<RoommateEntity>
    @Query("SELECT * FROM roommates WHERE ownerId = :ownerId AND active = 1 ORDER BY name COLLATE NOCASE")
    suspend fun active(ownerId: Long): List<RoommateEntity>
}

@Dao
interface MealDao {
    @Query("SELECT * FROM meal_sessions WHERE ownerId = :ownerId AND day = :day AND mealType = :mealType LIMIT 1")
    suspend fun find(ownerId: Long, day: String, mealType: String): MealSessionEntity?
    @Insert suspend fun insertSession(session: MealSessionEntity): Long
    @Update suspend fun updateSession(session: MealSessionEntity)
    @Query("DELETE FROM meal_attendance WHERE sessionId = :sessionId")
    suspend fun deleteAttendance(sessionId: Long)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: List<MealAttendanceEntity>)
    @Query("SELECT * FROM meal_attendance WHERE sessionId = :sessionId")
    suspend fun attendance(sessionId: Long): List<MealAttendanceEntity>
    @Query("""SELECT a.roommateId AS roommateId, COUNT(*) AS totalMeals,
        COALESCE(SUM(s.ratePaisa), 0) AS totalPaisa
        FROM meal_attendance a INNER JOIN meal_sessions s ON a.sessionId = s.id
        WHERE s.ownerId = :ownerId AND s.day BETWEEN :start AND :end AND a.present = 1
        GROUP BY a.roommateId""")
    suspend fun monthly(ownerId: Long, start: String, end: String): List<MealSummary>
}

@Dao
interface ExpenseDao {
    @Insert suspend fun insert(expense: ExpenseEntity): Long
    @Insert suspend fun insertShares(shares: List<ExpenseShareEntity>)
    @Query("SELECT * FROM expenses WHERE ownerId = :ownerId AND day BETWEEN :start AND :end ORDER BY day DESC, id DESC")
    suspend fun monthlyExpenses(ownerId: Long, start: String, end: String): List<ExpenseEntity>
    @Query("""SELECT es.roommateId AS roommateId, COALESCE(SUM(es.amountPaisa), 0) AS totalPaisa
        FROM expense_shares es INNER JOIN expenses e ON es.expenseId = e.id
        WHERE e.ownerId = :ownerId AND e.day BETWEEN :start AND :end
        GROUP BY es.roommateId""")
    suspend fun monthlyShares(ownerId: Long, start: String, end: String): List<ExpenseSummary>
}
