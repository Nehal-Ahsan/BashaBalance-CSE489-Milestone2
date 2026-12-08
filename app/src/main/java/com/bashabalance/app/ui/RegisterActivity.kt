package com.bashabalance.app.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bashabalance.app.data.AppDatabase
import com.bashabalance.app.data.UserEntity
import com.bashabalance.app.databinding.ActivityRegisterBinding
import com.bashabalance.app.util.Passwords
import com.bashabalance.app.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val database by lazy { AppDatabase.get(this) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnBackLogin.setOnClickListener { finish() }
        binding.btnRegister.setOnClickListener { register() }
    }

    private fun register() {
        val name = binding.inputName.text.toString().trim()
        val apartment = binding.inputApartment.text.toString().trim()
        val email = binding.inputEmail.text.toString().trim().lowercase(Locale.ROOT)
        val password = binding.inputPassword.text.toString()
        val confirm = binding.inputConfirm.text.toString()
        when {
            name.length < 2 || apartment.length < 2 -> { toast("Enter your name and apartment name"); return }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> { toast("Enter a valid email"); return }
            password.length < 8 -> { toast("Password must have at least 8 characters"); return }
            password != confirm -> { toast("Passwords do not match"); return }
        }
        binding.btnRegister.isEnabled = false
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    if (database.users().byEmail(email) != null) return@withContext null
                    val salt = Passwords.newSalt()
                    val chars = password.toCharArray()
                    val hash = try { Passwords.hash(chars, salt) } finally { chars.fill('\u0000') }
                    database.users().insert(UserEntity(
                        name = name, email = email, apartmentName = apartment,
                        passwordSalt = salt, passwordHash = hash
                    ))
                }
                if (result == null) toast("This email is already registered")
                else {
                    SessionManager(this@RegisterActivity).login(result)
                    startActivity(Intent(this@RegisterActivity, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                    finish()
                }
            } catch (e: Exception) {
                toast("Registration failed. Check whether the email is already in use.")
            } finally { binding.btnRegister.isEnabled = true }
        }
    }
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
