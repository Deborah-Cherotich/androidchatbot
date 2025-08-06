package com.example.debbiechatbot

import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.debbiechatbot.databinding.ActivityQuotesBinding
import kotlin.random.Random

class QuotesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityQuotesBinding

    private val quotes = listOf(
        "Believe you can and you're halfway there. - Theodore Roosevelt",
        "The only way to do great work is to love what you do. - Steve Jobs",
        "Success is not the key to happiness. Happiness is the key to success. - Albert Schweitzer",
        "Do what you can, with what you have, where you are. - Theodore Roosevelt"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuotesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Display initial quote
        showRandomQuote()

        binding.btnNewQuote.setOnClickListener {
            showRandomQuote()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun showRandomQuote() {
        val randomIndex = Random.nextInt(quotes.size)
        binding.tvQuote.text = quotes[randomIndex]

        // Add simple animation
        binding.tvQuote.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in))
    }
}
