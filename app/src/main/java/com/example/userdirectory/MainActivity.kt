package com.example.userdirectory

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.userdirectory.databinding.ActivityMainBinding
import com.example.userdirectory.views.userList.UserListFragment

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, UserListFragment())
                .commit()
        }
    }
}
