package com.example.homework

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : AppCompatActivity() {
    private lateinit var anrDetector: AnrDetector
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        anrDetector = AnrDetector()
        findViewById<AppCompatButton>(R.id.freezeButton).setOnClickListener {
            Log.d("ANR", "Заморожен")
            Thread.sleep(5000)
        }
        findViewById<AppCompatButton>(R.id.startDetector).setOnClickListener {
            anrDetector.start()
        }
        findViewById<AppCompatButton>(R.id.stopDetector).setOnClickListener {
            anrDetector.stop()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        anrDetector.stop()
    }
}