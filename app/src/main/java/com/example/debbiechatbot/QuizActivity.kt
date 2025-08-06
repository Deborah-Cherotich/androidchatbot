package com.example.debbiechatbot

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.debbiechatbot.databinding.ActivityQuizBinding

class QuizActivity : AppCompatActivity() {
    private lateinit var binding: ActivityQuizBinding
    private val quizQuestions = listOf(
        QuizQuestion(
            "What's the capital of France?",
            listOf("London", "Paris", "Berlin", "Madrid"),
            1
        ),
        QuizQuestion(
            "Which planet is known as the Red Planet?",
            listOf("Venus", "Mars", "Jupiter", "Saturn"),
            1
        )
    )
    private var currentQuestionIndex = 0
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupQuiz()
        setupNavigation()
    }

    private fun setupQuiz() {
        showQuestion()

        binding.option1.setOnClickListener { checkAnswer(0) }
        binding.option2.setOnClickListener { checkAnswer(1) }
        binding.option3.setOnClickListener { checkAnswer(2) }
        binding.option4.setOnClickListener { checkAnswer(3) }
    }

    private fun showQuestion() {
        val currentQuestion = quizQuestions[currentQuestionIndex]
        binding.questionText.text = currentQuestion.question
        binding.option1.text = currentQuestion.options[0]
        binding.option2.text = currentQuestion.options[1]
        binding.option3.text = currentQuestion.options[2]
        binding.option4.text = currentQuestion.options[3]
        binding.progressText.text = "${currentQuestionIndex + 1}/${quizQuestions.size}"
    }

    private fun checkAnswer(selectedOptionIndex: Int) {
        val currentQuestion = quizQuestions[currentQuestionIndex]
        if (selectedOptionIndex == currentQuestion.correctAnswerIndex) {
            score++
            showAnswerFeedback(true)
        } else {
            showAnswerFeedback(false)
        }

        if (currentQuestionIndex < quizQuestions.size - 1) {
            currentQuestionIndex++
            Handler(Looper.getMainLooper()).postDelayed({
                resetOptions()
                showQuestion()
            }, 1000)
        } else {
            showFinalScore()
        }
    }

    private fun showAnswerFeedback(isCorrect: Boolean) {
        val options = listOf(binding.option1, binding.option2, binding.option3, binding.option4)
        val currentQuestion = quizQuestions[currentQuestionIndex]

        // Highlight correct answer in green
        options[currentQuestion.correctAnswerIndex].setBackgroundColor(
            ContextCompat.getColor(this, R.color.correct_answer)
        )

        if (!isCorrect) {
            // Highlight wrong answer in red
            options.forEach { button ->
                if (button.isPressed) {
                    button.setBackgroundColor(
                        ContextCompat.getColor(this, R.color.wrong_answer)
                    )
                }
            }
        }
    }

    private fun resetOptions() {
        val options = listOf(binding.option1, binding.option2, binding.option3, binding.option4)
        options.forEach { button ->
            button.setBackgroundColor(
                ContextCompat.getColor(this, R.color.secondary_container)
            )
        }
    }

    private fun showFinalScore() {
        binding.quizContainer.visibility = View.GONE
        binding.resultContainer.visibility = View.VISIBLE
        binding.scoreText.text = "Your score: $score/${quizQuestions.size}"
    }

    private fun setupNavigation() {
        binding.btnRestart.setOnClickListener {
            currentQuestionIndex = 0
            score = 0
            binding.quizContainer.visibility = View.VISIBLE
            binding.resultContainer.visibility = View.GONE
            resetOptions()
            showQuestion()
        }

        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.fade_in, R.anim.slide_down)
        }
    }

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctAnswerIndex: Int
    )
}
