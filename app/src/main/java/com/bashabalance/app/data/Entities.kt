package com.bashabalance.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val apartmentName: String,
    val passwordSalt: String,
    val passwordHash: String
)

@Entity(tableName = "roommates", foreignKeys = [ForeignKey(
    entity = UserEntity::class, parentColumns = ["id"], childColumns = ["ownerId"],
    onDelete = ForeignKey.CASCADE
)], indices = [Index("ownerId")])
data class RoommateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: Long,
    val name: String,
    val phone: String,
    val joinedOn: String, // ISO yyyy-MM-dd
    val active: Boolean = true
)

@Entity(tableName = "meal_sessions", foreignKeys = [ForeignKey(
    entity = UserEntity::class, parentColumns = ["id"], childColumns = ["ownerId"],
    onDelete = ForeignKey.CASCADE
)], indices = [Index("ownerId"), Index(value = ["ownerId", "day", "mealType"], unique = true)])
data class MealSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: Long,
    val day: String,
    val mealType: String,
    val ratePaisa: Long
)

@Entity(tableName = "meal_attendance", primaryKeys = ["sessionId", "roommateId"], foreignKeys = [
    ForeignKey(entity = MealSessionEntity::class, parentColumns = ["id"], childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE),
    ForeignKey(entity = RoommateEntity::class, parentColumns = ["id"], childColumns = ["roommateId"], onDelete = ForeignKey.CASCADE)
], indices = [Index("sessionId"), Index("roommateId")])
data class MealAttendanceEntity(
    val sessionId: Long,
    val roommateId: Long,
    val present: Boolean
)

@Entity(tableName = "expenses", foreignKeys = [ForeignKey(
    entity = UserEntity::class, parentColumns = ["id"], childColumns = ["ownerId"],
    onDelete = ForeignKey.CASCADE
)], indices = [Index("ownerId")])
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: Long,
    val title: String,
    val category: String,
    val amountPaisa: Long,
    val day: String,
    val splitType: String,
    val previousReading: Double? = null,
    val currentReading: Double? = null,
    val unitRatePaisa: Long? = null
)

@Entity(tableName = "expense_shares", primaryKeys = ["expenseId", "roommateId"], foreignKeys = [
    ForeignKey(entity = ExpenseEntity::class, parentColumns = ["id"], childColumns = ["expenseId"], onDelete = ForeignKey.CASCADE),
    ForeignKey(entity = RoommateEntity::class, parentColumns = ["id"], childColumns = ["roommateId"], onDelete = ForeignKey.CASCADE)
], indices = [Index("expenseId"), Index("roommateId")])
data class ExpenseShareEntity(
    val expenseId: Long,
    val roommateId: Long,
    val amountPaisa: Long,
    val weightDays: Int
)

data class MealSummary(val roommateId: Long, val totalMeals: Int, val totalPaisa: Long)
data class ExpenseSummary(val roommateId: Long, val totalPaisa: Long)
