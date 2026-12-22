package com.example.q4lifecycle

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "Lifecycle"      // Logcat filter: tag:Lifecycle
        private val history = StringBuilder()    // on-screen list, survives rotation
    }

    private lateinit var tvLog: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        tvLog = findViewById(R.id.tvLog)
        Log.d(TAG, "onCreate called")
        show("onCreate")
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart called")
        show("onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")
        show("onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause called")
        show("onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop called")
        show("onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart called")
        show("onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy called")
        show("onDestroy")
    }

    // Also shows the calls on the phone screen
    private fun show(method: String) {
        history.appendLine("$method called")
        tvLog.text = history
    }
}
