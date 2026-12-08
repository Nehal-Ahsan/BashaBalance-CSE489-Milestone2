package com.bashabalance.app.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bashabalance.app.R
import com.bashabalance.app.data.AppDatabase
import com.bashabalance.app.data.RoommateEntity
import com.bashabalance.app.databinding.DialogMemberBinding
import com.bashabalance.app.databinding.FragmentMembersBinding
import com.bashabalance.app.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class MembersFragment : Fragment(R.layout.fragment_members) {
    private var _binding: FragmentMembersBinding? = null
    private val binding get() = _binding!!
    private val db by lazy { AppDatabase.get(requireContext()) }
    private val ownerId get() = SessionManager(requireContext()).userId

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMembersBinding.bind(view)
        binding.btnAddMember.setOnClickListener { memberDialog(null) }
        refresh()
    }

    private fun refresh() {
        val id = ownerId
        viewLifecycleOwner.lifecycleScope.launch {
            val records = withContext(Dispatchers.IO) { db.roommates().all(id) }
            if (_binding == null) return@launch
            binding.containerMembers.removeAllViews()
            if (records.isEmpty()) showEmpty(binding.containerMembers, "No roommates yet. Tap Add roommate.")
            records.forEach { roommate ->
                val status = if (roommate.active) "Active" else "Inactive"
                val card = requireContext().recordCard(roommate.name,
                    "Phone: ${roommate.phone.ifBlank { "Not provided" }} · Joined: ${roommate.joinedOn}",
                    "$status · Tap to edit")
                card.setOnClickListener { memberDialog(roommate) }
                binding.containerMembers.addView(card)
            }
        }
    }

    private fun memberDialog(existing: RoommateEntity?) {
        val viewBinding = DialogMemberBinding.inflate(layoutInflater)
        viewBinding.editName.setText(existing?.name.orEmpty())
        viewBinding.editPhone.setText(existing?.phone.orEmpty())
        viewBinding.editJoinDate.setText(existing?.joinedOn ?: LocalDate.now().toString())
        viewBinding.editJoinDate.setOnClickListener { selectDate(viewBinding.editJoinDate) }
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(if (existing == null) "Add roommate" else "Edit roommate")
            .setView(viewBinding.root)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .apply {
                if (existing != null) setNeutralButton(
                    if (existing.active) "Deactivate" else "Reactivate", null
                )
            }.create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = viewBinding.editName.text.toString().trim()
                val phone = viewBinding.editPhone.text.toString().trim()
                val joined = viewBinding.editJoinDate.text.toString()
                if (name.length < 2 || runCatching { LocalDate.parse(joined) }.isFailure) {
                    Toast.makeText(requireContext(), "Enter a name and valid join date", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val owner = ownerId
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        if (existing == null) db.roommates().insert(RoommateEntity(
                            ownerId = owner, name = name, phone = phone, joinedOn = joined))
                        else db.roommates().update(existing.copy(name = name, phone = phone, joinedOn = joined))
                    }
                    dialog.dismiss()
                    refresh()
                }
            }
            if (existing != null) dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        db.roommates().update(existing.copy(active = !existing.active))
                    }
                    dialog.dismiss()
                    refresh()
                }
            }
        }
        dialog.show()
    }

    private fun selectDate(field: EditText) {
        val day = runCatching { LocalDate.parse(field.text.toString()) }.getOrElse { LocalDate.now() }
        DatePickerDialog(requireContext(), { _, year, month, dayOfMonth ->
            field.setText(LocalDate.of(year, month + 1, dayOfMonth).toString())
        }, day.year, day.monthValue - 1, day.dayOfMonth).show()
    }

    override fun onDestroyView() { _binding = null; super.onDestroyView() }
}
