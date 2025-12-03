package com.example.myapplication

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityBmiBinding
import kotlin.math.pow

class BmiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBmiBinding
    private var isMetric = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBmiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.rgUnits.setOnCheckedChangeListener { _, checkedId ->
            isMetric = checkedId == R.id.rbMetric
            updateUnits()
        }

        binding.btnCalcBmi.setOnClickListener {
            calculateBmi()
        }
    }

    private fun updateUnits() {
        binding.layoutWeight.hint = if (isMetric) "Weight (kg)" else "Weight (lbs)"
        binding.layoutHeight.hint = if (isMetric) "Height (cm)" else "Height (in)"
        binding.etWeight.text?.clear()
        binding.etHeight.text?.clear()
        binding.resultLayout.visibility = View.GONE
    }

    private fun calculateBmi() {
        val weightStr = binding.etWeight.text.toString()
        val heightStr = binding.etHeight.text.toString()

        if (weightStr.isEmpty() || heightStr.isEmpty()) {
            Toast.makeText(this, "Please enter both weight and height", Toast.LENGTH_SHORT).show()
            return
        }

        val weight = weightStr.toFloatOrNull()
        val height = heightStr.toFloatOrNull()

        if (weight == null || height == null || weight <= 0 || height <= 0) {
            Toast.makeText(this, "Please enter valid positive numbers", Toast.LENGTH_SHORT).show()
            return
        }

        val bmi = if (isMetric) {
            weight / (height / 100).pow(2)
        } else {
            (weight / height.pow(2)) * 703
        }

        displayResult(bmi)
    }

    private fun displayResult(bmi: Float) {
        binding.resultLayout.visibility = View.VISIBLE
        binding.tvResultValue.text = String.format("%.1f", bmi)

        val (interpretation, colorString) = when {
            bmi < 18.5 -> "Underweight" to "#3498DB"
            bmi < 25 -> "Normal weight" to "#2ECC71"
            bmi < 30 -> "Overweight" to "#F1C40F"
            else -> "Obese" to "#E74C3C"
        }

        binding.tvResultInterpretation.text = interpretation
        binding.tvResultInterpretation.setTextColor(Color.parseColor(colorString))
    }
}
