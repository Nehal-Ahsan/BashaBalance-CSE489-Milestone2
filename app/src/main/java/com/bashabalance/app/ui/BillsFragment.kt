package com.bashabalance.app.ui

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bashabalance.app.R
import com.bashabalance.app.data.AppDatabase
import com.bashabalance.app.data.ExpenseEntity
import com.bashabalance.app.databinding.FragmentBillsBinding
import com.bashabalance.app.util.BillingMath
import com.bashabalance.app.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

class BillsFragment : Fragment(R.layout.fragment_bills) {
    private var _binding: FragmentBillsBinding? = null
    private val binding get() = _binding!!
    private val db by lazy { AppDatabase.get(requireContext()) }
    private val ownerId get() = SessionManager(requireContext()).userId
    private val categories = listOf("Electricity", "Gas", "Water", "Rent", "Internet", "Household supplies", "Cleaning", "Other")
    private val splitMethods = listOf("Equal", "Occupancy days")
    private var prepared: PreparedBill? = null
    private var previewRevision = 0

    private data class PreparedBill(
        val expense: ExpenseEntity,
        val shares: List<Triple<Long, Long, Int>>
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBillsBinding.bind(view)
        binding.spinnerCategory.adapter = ArrayAdapter(requireContext(),
            android.R.layout.simple_spinner_dropdown_item, categories)
        binding.spinnerSplit.adapter = ArrayAdapter(requireContext(),
            android.R.layout.simple_spinner_dropdown_item, splitMethods)
        binding.spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                binding.meterFields.visibility = if (position < 3) View.VISIBLE else View.GONE
                binding.amountField.visibility = if (position < 3) View.GONE else View.VISIBLE
                invalidatePreview()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        binding.spinnerSplit.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = invalidatePreview()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        listOf(binding.editTitle, binding.editPrev, binding.editCurrent,
            binding.editUnitRate, binding.editAmount).forEach { edit ->
            edit.addTextChangedListener { invalidatePreview() }
        }
        binding.btnPreviewBill.setOnClickListener { calculatePreview() }
        binding.btnSaveBill.setOnClickListener { saveBill() }
        binding.btnSaveBill.isEnabled = false
        refreshHistory()
    }

    private fun invalidatePreview() {
        previewRevision++
        prepared = null
        if (_binding != null) {
            binding.btnSaveBill.isEnabled = false
            binding.textBillPreview.text = "Tap Calculate split to preview this bill."
        }
    }

    private fun calculatePreview() {
        val category = categories[binding.spinnerCategory.selectedItemPosition]
        val isMeter = binding.spinnerCategory.selectedItemPosition < 3
        val title = binding.editTitle.text.toString().trim().ifBlank { "$category bill" }
        val amount = runCatching {
            if (isMeter) BillingMath.meterAmount(binding.editPrev.text.toString(),
                binding.editCurrent.text.toString(), binding.editUnitRate.text.toString())
            else BillingMath.toPaisa(binding.editAmount.text.toString())
        }.getOrElse {
            toast("Check the amount or meter readings: ${it.message}")
            return
        }
        if (amount <= 0L) { toast("The bill amount must be greater than zero"); return }
        val isOccupancy = binding.spinnerSplit.selectedItemPosition == 1
        val owner = ownerId
        val month = YearMonth.now()
        val revision = previewRevision
        binding.btnPreviewBill.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val members = withContext(Dispatchers.IO) { db.roommates().active(owner) }
                // Do not charge somebody who has not joined by the end of this month.
                val eligible = members.map { it to BillingMath.occupancyDays(it.joinedOn, month) }
                    .filter { it.second > 0 }
                if (revision != previewRevision || _binding == null) return@launch
                if (eligible.isEmpty()) { toast("Add an eligible active roommate first"); return@launch }
                val weights = eligible.map { (member, days) ->
                    member.id to if (isOccupancy) days else 1
                }
                val shares = BillingMath.split(amount, weights)
                val breakdown = eligible.map { (member, days) ->
                    "${member.name}: ${BillingMath.display(shares.getValue(member.id))}" +
                        if (isOccupancy) " ($days days)" else ""
                }
                val header = "$category: ${BillingMath.display(amount)} · ${splitMethods[binding.spinnerSplit.selectedItemPosition]}"
                val summary = (listOf(header) + breakdown).joinToString("\n")
                val expense = ExpenseEntity(ownerId = owner, title = title, category = category,
                    amountPaisa = amount, day = LocalDate.now().toString(),
                    splitType = splitMethods[binding.spinnerSplit.selectedItemPosition],
                    previousReading = if (isMeter) binding.editPrev.text.toString().toDouble() else null,
                    currentReading = if (isMeter) binding.editCurrent.text.toString().toDouble() else null,
                    unitRatePaisa = if (isMeter) BillingMath.toPaisa(binding.editUnitRate.text.toString()) else null)
                prepared = PreparedBill(expense, eligible.map { (member, days) ->
                    Triple(member.id, shares.getValue(member.id), if (isOccupancy) days else 1)
                })
                binding.textBillPreview.text = summary
                binding.btnSaveBill.isEnabled = true
            } catch (e: Exception) {
                toast("Unable to calculate bill: ${e.localizedMessage ?: "Invalid input"}")
            } finally { if (_binding != null) binding.btnPreviewBill.isEnabled = true }
        }
    }

    private fun saveBill() {
        val entry = prepared ?: run { toast("Calculate split first"); return }
        binding.btnSaveBill.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) { db.saveExpense(entry.expense, entry.shares) }
                toast("Bill saved successfully")
                prepared = null
                binding.textBillPreview.text = "Bill saved. Enter details for another bill."
                refreshHistory()
            } catch (e: Exception) {
                toast("Unable to save bill")
                binding.btnSaveBill.isEnabled = true
            }
        }
    }

    private fun refreshHistory() {
        val owner = ownerId
        val month = YearMonth.now()
        viewLifecycleOwner.lifecycleScope.launch {
            val expenses = withContext(Dispatchers.IO) {
                db.expenses().monthlyExpenses(owner, month.atDay(1).toString(), month.atEndOfMonth().toString())
            }
            if (_binding == null) return@launch
            binding.containerBills.removeAllViews()
            if (expenses.isEmpty()) showEmpty(binding.containerBills, "No saved bills this month.")
            expenses.forEach { expense ->
                binding.containerBills.addView(requireContext().recordCard(expense.title,
                    "${expense.category} · ${expense.day} · ${expense.splitType}",
                    "Amount: ${BillingMath.display(expense.amountPaisa)}"))
            }
        }
    }

    private fun toast(message: String) = Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    override fun onDestroyView() { _binding = null; super.onDestroyView() }
}
