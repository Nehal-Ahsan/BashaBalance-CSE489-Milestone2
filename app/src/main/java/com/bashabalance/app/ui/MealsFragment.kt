package com.bashabalance.app.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.Toast
import android.widget.AdapterView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bashabalance.app.R
import com.bashabalance.app.data.AppDatabase
import com.bashabalance.app.data.MealSessionEntity
import com.bashabalance.app.databinding.FragmentMealsBinding
import com.bashabalance.app.util.BillingMath
import com.bashabalance.app.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

class MealsFragment : Fragment(R.layout.fragment_meals) {
    private var _binding: FragmentMealsBinding? = null
    private val binding get() = _binding!!
    private val db by lazy { AppDatabase.get(requireContext()) }
    private val ownerId get() = SessionManager(requireContext()).userId
    private val types = listOf("Breakfast", "Lunch", "Dinner")
    private val defaults = listOf("30", "60", "50")
    private var selectedDate: LocalDate = LocalDate.now()
    private var loadSerial: Int = 0
    private val attendanceViews = linkedMapOf<Long, CheckBox>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMealsBinding.bind(view)
        binding.spinnerMealType.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, types)
        binding.spinnerMealType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { loadSelectedMeal() }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        binding.btnMealDate.setOnClickListener {
            DatePickerDialog(requireContext(), { _, year, month, day ->
                selectedDate = LocalDate.of(year, month + 1, day)
                loadSelectedMeal()
            }, selectedDate.year, selectedDate.monthValue - 1, selectedDate.dayOfMonth).show()
        }
        binding.btnSaveAttendance.setOnClickListener { save() }
        loadSelectedMeal()
    }

    private fun loadSelectedMeal() {
        if (_binding == null) return
        val owner = ownerId
        val type = types[binding.spinnerMealType.selectedItemPosition.coerceAtLeast(0)]
        val day = selectedDate.toString()
        val serial = ++loadSerial
        binding.btnMealDate.text = "Date: $day"
        binding.textMealStatus.text = ""
        viewLifecycleOwner.lifecycleScope.launch {
            val data = withContext(Dispatchers.IO) {
                val members = db.roommates().all(owner)
                val session = db.meals().find(owner, day, type)
                val existingAttendance = session?.let { db.meals().attendance(it.id) }.orEmpty()
                Triple(members, session, existingAttendance)
            }
            if (serial != loadSerial || _binding == null) return@launch
            val (members, session, previousAttendance) = data
            val states = previousAttendance.associate { it.roommateId to it.present }
            val visibleMembers = members.filter { member ->
                member.joinedOn <= day && (member.active || states.containsKey(member.id))
            }
            val suggestedRate = defaults[types.indexOf(type)]
            binding.editMealRate.setText(session?.ratePaisa?.let { BillingMath.display(it).removePrefix("৳") }
                ?: suggestedRate)
            attendanceViews.clear()
            binding.containerAttendance.removeAllViews()
            if (visibleMembers.isEmpty()) showEmpty(binding.containerAttendance, "Add a roommate who has joined by this date.")
            visibleMembers.forEach { member ->
                val checkbox = CheckBox(requireContext()).apply {
                    text = if (member.active) member.name else "${member.name} (inactive)"
                    textSize = 15f
                    isChecked = states[member.id] ?: false
                    setPadding(requireContext().dp(8), requireContext().dp(5), 0, requireContext().dp(5))
                }
                attendanceViews[member.id] = checkbox
                binding.containerAttendance.addView(checkbox)
            }
            loadReport()
        }
    }

    private fun save() {
        if (attendanceViews.isEmpty()) { toast("Add a roommate first"); return }
        val rate = runCatching { BillingMath.toPaisa(binding.editMealRate.text.toString()) }.getOrNull()
        if (rate == null || rate <= 0L) { toast("Enter a positive price for this meal"); return }
        val owner = ownerId
        val type = types[binding.spinnerMealType.selectedItemPosition]
        val day = selectedDate.toString()
        val presentRows = attendanceViews.map { it.key to it.value.isChecked }
        binding.btnSaveAttendance.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    db.saveMeal(MealSessionEntity(ownerId = owner, day = day,
                        mealType = type, ratePaisa = rate), presentRows)
                }
                if (_binding != null && day == selectedDate.toString() &&
                    type == types[binding.spinnerMealType.selectedItemPosition]) {
                    binding.textMealStatus.text = "Saved $type for $day · ${presentRows.count { it.second }} present"
                    loadReport()
                }
            } catch (e: Exception) { toast("Could not save attendance") }
            finally { if (_binding != null) binding.btnSaveAttendance.isEnabled = true }
        }
    }

    private fun loadReport() {
        val owner = ownerId
        val month = YearMonth.from(selectedDate)
        viewLifecycleOwner.lifecycleScope.launch {
            val (members, totals) = withContext(Dispatchers.IO) {
                db.roommates().all(owner) to db.meals().monthly(
                    owner, month.atDay(1).toString(), month.atEndOfMonth().toString())
            }
            if (_binding == null || month != YearMonth.from(selectedDate)) return@launch
            binding.containerMealReport.removeAllViews()
            if (members.isEmpty()) showEmpty(binding.containerMealReport, "Monthly report will appear after adding members.")
            val byId = totals.associateBy { it.roommateId }
            members.forEach { member ->
                val summary = byId[member.id]
                binding.containerMealReport.addView(requireContext().recordCard(
                    member.name, "${summary?.totalMeals ?: 0} meals in $month",
                    "Charge: ${BillingMath.display(summary?.totalPaisa ?: 0L)}"
                ))
            }
        }
    }

    private fun toast(message: String) = Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    override fun onDestroyView() { ++loadSerial; attendanceViews.clear(); _binding = null; super.onDestroyView() }
}
