package com.bashabalance.app.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bashabalance.app.R
import com.bashabalance.app.data.AppDatabase
import com.bashabalance.app.databinding.FragmentDashboardBinding
import com.bashabalance.app.util.BillingMath
import com.bashabalance.app.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDashboardBinding.bind(view)
        binding.btnLogout.setOnClickListener { (requireActivity() as MainActivity).backToLogin() }
        loadDashboard()
    }

    private fun loadDashboard() {
        val ownerId = SessionManager(requireContext()).userId
        val month = YearMonth.now()
        binding.textMonth.text = month.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                val db = AppDatabase.get(appContext)
                val members = db.roommates().all(ownerId)
                val meals = db.meals().monthly(ownerId, month.atDay(1).toString(), month.atEndOfMonth().toString())
                val shares = db.expenses().monthlyShares(ownerId, month.atDay(1).toString(), month.atEndOfMonth().toString())
                val expenses = db.expenses().monthlyExpenses(ownerId, month.atDay(1).toString(), month.atEndOfMonth().toString())
                DashboardData(members.map { it.id to it.name }, members.count { it.active },
                    meals.associate { it.roommateId to it.totalPaisa },
                    meals.associate { it.roommateId to it.totalMeals },
                    shares.associate { it.roommateId to it.totalPaisa },
                    expenses.sumOf { it.amountPaisa })
            }
            if (_binding == null) return@launch
            val totalMeals = result.mealCharges.values.sum()
            binding.textGrandTotal.text = BillingMath.display(totalMeals + result.totalExpenses)
            binding.textStatistics.text = "Active roommates: ${result.activeCount}\n" +
                "Shared expenses: ${BillingMath.display(result.totalExpenses)}\n" +
                "Meal charges: ${BillingMath.display(totalMeals)}\n" +
                "Attended meals: ${result.mealCounts.values.sum()}"
            binding.containerSummary.removeAllViews()
            if (result.members.isEmpty()) showEmpty(binding.containerSummary, "Add your first roommate using the Members tab.")
            result.members.forEach { (id, name) ->
                val bill = result.shares[id] ?: 0L
                val meal = result.mealCharges[id] ?: 0L
                binding.containerSummary.addView(requireContext().recordCard(
                    name, "Bills: ${BillingMath.display(bill)} · Meals: ${BillingMath.display(meal)}",
                    "Total recorded charge: ${BillingMath.display(bill + meal)} · ${result.mealCounts[id] ?: 0} meals"
                ))
            }
        }
    }

    private data class DashboardData(
        val members: List<Pair<Long, String>>,
        val activeCount: Int,
        val mealCharges: Map<Long, Long>,
        val mealCounts: Map<Long, Int>,
        val shares: Map<Long, Long>,
        val totalExpenses: Long
    )
    override fun onDestroyView() { _binding = null; super.onDestroyView() }
}
