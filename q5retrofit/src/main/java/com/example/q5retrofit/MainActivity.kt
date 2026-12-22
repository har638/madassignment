package com.example.q5retrofit

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val listView = findViewById<ListView>(R.id.listView)

        // Network call runs in a coroutine, so the UI is not blocked
        lifecycleScope.launch {
            try {
                val users = RetrofitClient.api.getUsers()
                val rows = users.map { "${it.name}\n${it.email}" }
                listView.adapter = ArrayAdapter(
                    this@MainActivity, android.R.layout.simple_list_item_1, rows
                )
                tvStatus.text = "Users from web service: ${users.size}"
            } catch (e: Exception) {
                tvStatus.text = "Error: ${e.message}"
            }
        }
    }
}
