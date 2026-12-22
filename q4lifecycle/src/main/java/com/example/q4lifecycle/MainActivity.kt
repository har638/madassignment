package com.example.q4lifecycle

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // Kept in the companion object so the history survives rotation
    companion object {
        private val history = StringBuilder()
    }

    private lateinit var tvLog: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        tvLog = findViewById(R.id.tvLog)
        show("onCreate")
    }

    override fun onStart()   { super.onStart();   show("onStart") }
    override fun onResume()  { super.onResume();  show("onResume") }
    override fun onPause()   { super.onPause();   show("onPause") }
    override fun onStop()    { super.onStop();    show("onStop") }
    override fun onRestart() { super.onRestart(); show("onRestart") }
    override fun onDestroy() { super.onDestroy(); show("onDestroy") }

    private fun show(method: String) {
        Log.d("Lifecycle", "$method called")     // see in Logcat
        history.appendLine("$method called")
        tvLog.text = history                     // see on screen
    }
}
