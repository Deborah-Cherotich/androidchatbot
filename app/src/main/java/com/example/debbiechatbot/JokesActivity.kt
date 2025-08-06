package com.example.debbiechatbot

import android.os.Bundle
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.debbiechatbot.databinding.ActivityJokesBinding

class JokesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityJokesBinding
    private val jokes = listOf(
        "Why don't scientists trust atoms?\nBecause they make up everything!",
        "Parallel lines have so much in common...\nIt's a shame they'll never meet.",
        "Why did the scarecrow win an award?\nBecause he was outstanding in his field!"
    )
    private var currentJokeIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJokesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupJokes()
        setupNavigation()
    }

    private fun setupJokes() {
        showJoke()

        binding.btnNewJoke.setOnClickListener {
            currentJokeIndex = (currentJokeIndex + 1) % jokes.size
            showJokeWithAnimation()
        }
    }

    private fun showJoke() {
        binding.jokeText.text = jokes[currentJokeIndex]
    }

    private fun showJokeWithAnimation() {
        val fadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out)
        fadeOut.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}

            override fun onAnimationRepeat(animation: Animation?) {}

            override fun onAnimationEnd(animation: Animation?) {
                showJoke()
                binding.jokeText.startAnimation(
                    AnimationUtils.loadAnimation(this@JokesActivity, R.anim.fade_in)
                )
            }
        })

        binding.jokeText.startAnimation(fadeOut)
    }

    private fun setupNavigation() {
        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.fade_in, R.anim.slide_down)
        }
    }
}
