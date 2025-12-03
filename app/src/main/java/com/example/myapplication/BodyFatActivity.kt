package com.example.myapplication

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityBodyFatBinding
import kotlin.math.log10
import kotlin.math.pow

class BodyFatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBodyFatBinding

    private var isMetric = false
    private var isMale = true
    private var isBmiMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBodyFatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRadioGroups()
        setupSeekBar()
        setupCalculateButton()

        updateUiForCurrentState()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRadioGroups() {
        binding.rgCalculatorType.setOnCheckedChangeListener { _, checkedId ->
            isBmiMode = checkedId == R.id.rbBmiCalculator
            updateUiForCurrentState()
        }

        binding.rgUnits.setOnCheckedChangeListener { _, checkedId ->
            isMetric = checkedId == R.id.rbMetric
            updateUiForCurrentState()
        }

        binding.rgGender.setOnCheckedChangeListener { _, checkedId ->
            isMale = checkedId == R.id.rbMale
            updateUiForCurrentState()
        }
    }

    private fun setupSeekBar() {
        binding.sbHeight.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val height = if (isMetric) progress + 120 else progress + 48 // cm or inches
                val unit = if (isMetric) "cm" else "in"
                binding.tvHeightValue.text = "$height $unit"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupCalculateButton() {
        binding.btnCalculate.setOnClickListener {
            calculate()
        }
        binding.btnSave.setOnClickListener {
            Toast.makeText(this, "Save functionality not implemented yet.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateUiForCurrentState() {
        // Clear previous results and inputs
        clearInputs()
        binding.resultSection.visibility = View.GONE

        // --- Update UI for BMI vs Body Fat mode ---
        binding.bodyFatInputsLayout.visibility = if (isBmiMode) View.GONE else View.VISIBLE
        binding.rgGender.visibility = if (isBmiMode) View.GONE else View.VISIBLE
        binding.hipInputLayout.visibility = if (!isBmiMode && !isMale) View.VISIBLE else View.GONE


        // --- Update UI for Metric vs Imperial units ---
        val heightHint = if (isMetric) "Height (cm)" else "Height (in)"
        val weightHint = if (isMetric) "Weight (kg)" else "Weight (lbs)"
        val waistHint = if (isMetric) "Waist (cm)" else "Waist (in)"
        val neckHint = if (isMetric) "Neck (cm)" else "Neck (in)"
        val hipHint = if (isMetric) "Hip (cm)" else "Hip (in)"

        val minHeight = if (isMetric) 120 else 48 // 120cm or 48in
        val maxHeight = if (isMetric) 220 else 96 // 220cm or 96in
        binding.sbHeight.max = maxHeight - minHeight
        binding.sbHeight.progress = (maxHeight - minHeight) / 2

        val currentHeight = binding.sbHeight.progress + minHeight
        binding.tvHeightValue.text = "$currentHeight ${if (isMetric) "cm" else "in"}"

        binding.etWeight.hint = weightHint
        binding.etWaist.hint = waistHint
        binding.etNeck.hint = neckHint
        binding.etHip.hint = hipHint
    }

    private fun clearInputs() {
        binding.etWeight.text.clear()
        binding.etWaist.text.clear()
        binding.etNeck.text.clear()
        binding.etHip.text.clear()
    }

    private fun calculate() {
        val heightVal = (binding.sbHeight.progress + if (isMetric) 120 else 48).toFloat()
        val weightVal = binding.etWeight.text.toString().toFloatOrNull()

        if (weightVal == null || weightVal <= 0) {
            Toast.makeText(this, "Please enter a valid weight.", Toast.LENGTH_SHORT).show()
            return
        }

        if (isBmiMode) {
            val bmi = if (isMetric) {
                weightVal / (heightVal / 100).pow(2)
            } else {
                (weightVal / heightVal.pow(2)) * 703
            }
            displayBmiResult(bmi)
        } else {
            // Body Fat Calculation
            val waistVal = binding.etWaist.text.toString().toFloatOrNull()
            val neckVal = binding.etNeck.text.toString().toFloatOrNull()

            if (waistVal == null || waistVal <= 0 || neckVal == null || neckVal <= 0) {
                Toast.makeText(this, "Please enter valid waist and neck measurements.", Toast.LENGTH_SHORT).show()
                return
            }

            var bodyFatPercentage: Float
            if (isMale) {
                bodyFatPercentage = if(isMetric) {
                    (495 / (1.0324 - 0.19077 * log10(waistVal - neckVal) + 0.15456 * log10(heightVal))) - 450
                } else { // Imperial
                    (495 / (1.0324 - 0.19077 * log10(waistVal - neckVal) + 0.15456 * log10(heightVal))) - 450
                }.toFloat()
            } else { // Female
                val hipVal = binding.etHip.text.toString().toFloatOrNull()
                if (hipVal == null || hipVal <= 0) {
                    Toast.makeText(this, "Please enter a valid hip measurement for female calculation.", Toast.LENGTH_SHORT).show()
                    return
                }
                bodyFatPercentage = if(isMetric) {
                    (495 / (1.29579 - 0.35004 * log10(waistVal + hipVal - neckVal) + 0.22100 * log10(heightVal))) - 450
                } else { // Imperial
                    (495 / (1.29579 - 0.35004 * log10(waistVal + hipVal - neckVal) + 0.22100 * log10(heightVal))) - 450
                }.toFloat()
            }
            displayBodyFatResult(bodyFatPercentage)
        }
    }

    private fun displayBmiResult(bmi: Float) {
        binding.resultSection.visibility = View.VISIBLE
        binding.tvResultTitle.text = "Your BMI"
        binding.tvResultValue.text = String.format("%.1f", bmi)

        val (interpretation, color) = when {
            bmi < 18.5 -> "Underweight" to "#3498DB" // Blue
            bmi < 25 -> "Normal" to "#2ECC71"        // Green
            bmi < 30 -> "Overweight" to "#F1C40F"    // Yellow
            else -> "Obese" to "#E74C3C"             // Red
        }
        binding.tvResultInterpretation.text = interpretation
        binding.tvResultInterpretation.setTextColor(Color.parseColor(color))
    }

    private fun displayBodyFatResult(bfp: Float) {
        binding.resultSection.visibility = View.VISIBLE
        binding.tvResultTitle.text = "Your Body Fat"
        binding.tvResultValue.text = String.format("%.1f%%", bfp)

        val (interpretation, color) = if (isMale) {
            when {
                bfp < 6 -> "Essential Fat" to "#3498DB"
                bfp < 14 -> "Athletes" to "#27AE60"
                bfp < 18 -> "Fitness" to "#2ECC71"
                bfp < 25 -> "Average" to "#F1C40F"
                else -> "Obese" to "#E74C3C"
            }
        } else { // Female
            when {
                bfp < 14 -> "Essential Fat" to "#3498DB"
                bfp < 21 -> "Athletes" to "#27AE60"
                bfp < 25 -> "Fitness" to "#2ECC71"
                bfp < 32 -> "Average" to "#F1C40F"
                else -> "Obese" to "#E74C3C"
            }
        }
        binding.tvResultInterpretation.text = interpretation
        binding.tvResultInterpretation.setTextColor(Color.parseColor(color))
    }
}
