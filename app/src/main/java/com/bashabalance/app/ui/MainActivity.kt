package com.bashabalance.app.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bashabalance.app.R
import com.bashabalance.app.data.AppDatabase
import com.bashabalance.app.databinding.ActivityMainBinding
import com.bashabalance.app.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val userId = SessionManager(this).userId
        if (userId <= 0) { backToLogin(); return }
        lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) { AppDatabase.get(this@MainActivity).users().byId(userId) }
            if (user == null) backToLogin()
            else binding.textApartment.text = "${user.apartmentName} · ${user.name}"
        }
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_members -> MembersFragment()
                R.id.nav_meals -> MealsFragment()
                R.id.nav_bills -> BillsFragment()
                else -> DashboardFragment()
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.mainContent, fragment).commit()
            true
        }
        if (savedInstanceState == null) binding.bottomNavigation.selectedItemId = R.id.nav_home
    }

    fun backToLogin() {
        SessionManager(this).logout()
        startActivity(Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
