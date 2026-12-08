package com.bashabalance.app.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bashabalance.app.data.AppDatabase
import com.bashabalance.app.databinding.ActivityLoginBinding
import com.bashabalance.app.util.Passwords
import com.bashabalance.app.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val database by lazy { AppDatabase.get(this) }
    private val session by lazy { SessionManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        binding.btnLogin.setOnClickListener { attemptLogin() }
        if (session.userId > 0L) {
            lifecycleScope.launch {
                val user = withContext(Dispatchers.IO) { database.users().byId(session.userId) }
                if (user != null) openMain() else session.logout()
            }
        }
    }

    private fun attemptLogin() {
        val email = binding.inputEmail.text.toString().trim().lowercase(Locale.ROOT)
        val password = binding.inputPassword.text.toString()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches() || password.isBlank()) {
            toast("Enter a valid email and password")
            return
        }
        binding.btnLogin.isEnabled = false
        lifecycleScope.launch {
            try {
                val user = withContext(Dispatchers.IO) {
                    val account = database.users().byEmail(email) ?: return@withContext null
                    val chars = password.toCharArray()
                    val valid = try { Passwords.matches(chars, account.passwordSalt, account.passwordHash) }
                        finally { chars.fill('\u0000') }
                    if (valid) account else null
                }
                if (user == null) toast("Email or password is incorrect")
                else {
                    session.login(user.id)
                    openMain()
                }
            } catch (e: Exception) {
                toast("Unable to log in: ${e.localizedMessage ?: "database error"}")
            } finally { binding.btnLogin.isEnabled = true }
        }
    }

    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
