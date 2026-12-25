package com.anis.gmailcreator

import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileWriter

class MainActivity : AppCompatActivity() {

    private lateinit var emailName: EditText
    private lateinit var accountCount: EditText
    private lateinit var recoveryEmail: EditText
    private lateinit var createBtn: Button
    private lateinit var statusText: TextView
    private lateinit var resultsList: TextView

    private val client = OkHttpClient()
    private val scope = CoroutineScope(Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        emailName = findViewById(R.id.emailName)
        accountCount = findViewById(R.id.accountCount)
        recoveryEmail = findViewById(R.id.recoveryEmail)
        createBtn = findViewById(R.id.createBtn)
        statusText = findViewById(R.id.statusText)
        resultsList = findViewById(R.id.resultsList)

        createBtn.setOnClickListener {
            startAccountCreation()
        }
    }

    private fun startAccountCreation() {
        val name = emailName.text.toString().trim()
        val countText = accountCount.text.toString().trim()
        val recovery = recoveryEmail.text.toString().trim()

        if (name.isEmpty() || countText.isEmpty()) {
            Toast.makeText(this, "Email name aur count bharo", Toast.LENGTH_SHORT).show()
            return
        }

        val count = countText.toIntOrNull() ?: 10
        statusText.text = "Creating $count accounts..."

        scope.launch {
            val results = mutableListOf<Triple<String, String, String>>()
            for (i in 1..count) {
                val email = "$name$i@gmail.com"
                val password = generatePassword()
                val recoveryAddr = if (recovery.isNotEmpty()) recovery else email

                // Simulate account creation
                val success = createAccount(email, password, recoveryAddr)
                if (success) {
                    results.add(Triple(email, password, recoveryAddr))
                    resultsList.append("$email | $password | Recovery: $recoveryAddr\n")
                } else {
                    resultsList.append("$email | FAILED\n")
                }
            }

            statusText.text = "Done! ${results.size} accounts created."
            saveToCsv(results)
        }
    }

    private suspend fun createAccount(email: String, password: String, recovery: String): Boolean = withContext(Dispatchers.IO) {
        // This is where actual API call would go
        delay(500) // Simulate API delay
        true
    }

    private fun generatePassword(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#"
        return (1..12)
            .map { chars.random() }
            .joinToString("")
    }

    private fun saveToCsv(results: List<Triple<String, String, String>>) {
        scope.launch(Dispatchers.IO) {
            try {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(downloadsDir, "gmail_accounts.csv")
                val writer = FileWriter(file, true)
                writer.append("Email,Password,Recovery\n")
                results.forEach { (email, password, recovery) ->
                    writer.append("$email,$password,$recovery\n")
                }
                writer.close()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Saved to Downloads/gmail_accounts.csv", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Save failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
