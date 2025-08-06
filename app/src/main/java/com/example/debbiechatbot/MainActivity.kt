package com.example.debbiechatbot

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.debbiechatbot.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_ChatBotApp)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupChat()
        setupNavigation()
    }

    private fun setupChat() {
        binding.btnSend.setOnClickListener {
            val userMessage = binding.etMessage.text.toString()
            if (userMessage.isNotEmpty()) {
                addMessageToChat(userMessage, true)
                binding.etMessage.text?.clear()
                respondToMessage(userMessage)
            }
        }
    }

    private fun addMessageToChat(message: String, isUser: Boolean) {
        val messageView = TextView(this).apply {
            text = message
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 16f
            setPadding(32, 16, 32, 16)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = if (isUser) Gravity.END else Gravity.START
                setMargins(8, 4, 8, 4)
            }
            background = ContextCompat.getDrawable(
                this@MainActivity,
                if (isUser) R.drawable.user_message_bg else R.drawable.bot_message_bg
            )
        }

        binding.chatContainer.addView(messageView)
        binding.scrollView.post { binding.scrollView.fullScroll(View.FOCUS_DOWN) }
    }

    private fun respondToMessage(message: String) {
        val responses = mapOf(
            "hi" to "Hello there! How can I help you today?",
            "hello" to "Hi! What would you like to do?",
            "quote" to "Let me get you a motivational quote! 🌟",
            "quiz" to "I have some fun quizzes for you! 📝",
            "joke" to "Want to hear a funny joke? 😂"
        )

        val response = responses[message.lowercase()]
            ?: "I'm still learning. Try asking for a quote, quiz, or joke!"
        addMessageToChat(response, false)
    }

    private fun setupNavigation() {
        // Quotes Button
        binding.btnQuotes.setOnClickListener {
            startActivity(Intent(this, QuotesActivity::class.java))
            overridePendingTransition(R.anim.slide_up, R.anim.fade_in)
        }

        // Add these buttons in XML first before using ↓
        binding.btnQuotes?.setOnClickListener {
            startActivity(Intent(this, QuizActivity::class.java))
            overridePendingTransition(R.anim.slide_up, R.anim.fade_in)
        }

        binding.btnSend?.setOnClickListener {
            startActivity(Intent(this, JokesActivity::class.java))
            overridePendingTransition(R.anim.slide_up, R.anim.fade_in)
        }

        binding.buttonGrid?.setOnClickListener {
            startActivity(Intent(this, RemindersActivity::class.java))
            overridePendingTransition(R.anim.slide_up, R.anim.fade_in)
        }
    }
}
