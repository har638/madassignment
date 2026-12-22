package com.example.q1menu

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val btnMenu = findViewById<Button>(R.id.btnMenu)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        btnMenu.setOnClickListener {
            val popup = PopupMenu(this, btnMenu)          // anchor = button
            popup.menuInflater.inflate(R.menu.popup_menu, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                tvResult.text = "Selected: ${item.title}"
                true
            }
            popup.show()
        }
    }
}
