package com.bashabalance.app.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

/** Money is stored as whole paisa; UI inputs use taka. */
object BillingMath {
    fun toPaisa(input: String): Long {
        val amount = try {
            BigDecimal(input.trim()).setScale(2, RoundingMode.UNNECESSARY)
        } catch (error: ArithmeticException) {
            throw IllegalArgumentException("Use no more than two decimal places", error)
        }
        require(amount.signum() >= 0) { "Amount must be zero or positive" }
        return amount.movePointRight(2).longValueExact()
    }

    fun display(paisa: Long): String = "৳" + BigDecimal.valueOf(paisa, 2)
        .stripTrailingZeros().toPlainString()

    fun meterAmount(previous: String, current: String, rateTaka: String): Long {
        val previousValue = BigDecimal(previous.trim())
        val currentValue = BigDecimal(current.trim())
        require(previousValue.signum() >= 0 && currentValue >= previousValue) {
            "Current reading must be at least the previous reading"
        }
        val ratePaisa = toPaisa(rateTaka)
        require(ratePaisa > 0) { "Rate must be greater than zero" }
        return (currentValue - previousValue).multiply(BigDecimal.valueOf(ratePaisa))
            .setScale(0, RoundingMode.HALF_UP).longValueExact()
    }

    /** Integer-only proportional allocation; the last pennies are deterministic. */
    fun split(amountPaisa: Long, weights: List<Pair<Long, Int>>): Map<Long, Long> {
        require(amountPaisa >= 0 && weights.isNotEmpty())
        require(weights.all { it.second > 0 })
        require(weights.map { it.first }.distinct().size == weights.size)
        val sum = weights.sumOf { it.second.toLong() }
        val allocations = weights.associate { (id, weight) ->
            id to BigDecimal.valueOf(amountPaisa).multiply(BigDecimal.valueOf(weight.toLong()))
                .divideToIntegralValue(BigDecimal.valueOf(sum)).longValueExact()
        }.toMutableMap()
        var remainder = amountPaisa - allocations.values.sum()
        for ((id, _) in weights.sortedBy { it.first }) {
            if (remainder == 0L) break
            allocations[id] = allocations.getValue(id) + 1
            remainder--
        }
        return allocations
    }

    fun occupancyDays(joinedOn: String, month: YearMonth): Int {
        val joined = LocalDate.parse(joinedOn)
        val first = month.atDay(1)
        val last = month.atEndOfMonth()
        if (joined.isAfter(last)) return 0
        return java.time.temporal.ChronoUnit.DAYS.between(
            if (joined.isAfter(first)) joined else first, last
        ).toInt() + 1
    }
}
