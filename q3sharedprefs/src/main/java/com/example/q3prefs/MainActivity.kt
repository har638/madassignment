package com.example.q3prefs

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE)
        val etName = findViewById<EditText>(R.id.etName)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        // CREATE
        findViewById<Button>(R.id.btnCreate).setOnClickListener {
            val name = etName.text.toString()
            prefs.edit().putString("name", name).apply()
            tvResult.text = "Created: $name"
        }

        // READ
        findViewById<Button>(R.id.btnRead).setOnClickListener {
            val name = prefs.getString("name", "No data found")
            tvResult.text = "Read: $name"
        }

        // UPDATE (only if the key already exists)
        findViewById<Button>(R.id.btnUpdate).setOnClickListener {
            if (prefs.contains("name")) {
                val name = etName.text.toString()
                prefs.edit().putString("name", name).apply()
                tvResult.text = "Updated: $name"
            } else {
                tvResult.text = "Nothing to update"
            }
        }

        // DELETE
        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            prefs.edit().remove("name").apply()
            tvResult.text = "Deleted"
        }
    }
}
