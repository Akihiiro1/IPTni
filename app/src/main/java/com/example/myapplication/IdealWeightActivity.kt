package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityIdealWeightBinding

class IdealWeightActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIdealWeightBinding

    private var isMetric = true
    private var isMale = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIdealWeightBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRadioGroups()
        setupCalculateButton()

        updateUiForUnits()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRadioGroups() {
        binding.rgUnitsIW.setOnCheckedChangeListener { _, checkedId ->
            isMetric = checkedId == R.id.rbMetricIW
            updateUiForUnits()
        }
        binding.rgGenderIW.setOnCheckedChangeListener { _, checkedId ->
            isMale = checkedId == R.id.rbMaleIW
        }
    }

    private fun setupCalculateButton() {
        binding.btnCalcIW.setOnClickListener {
            calculateIdealWeight()
        }
    }

    private fun updateUiForUnits() {
        binding.tilHeightIW.hint = if (isMetric) "Height (cm)" else "Height (inches)"
        binding.etHeightIW.text?.clear()
        binding.resultCardIW.visibility = View.GONE
    }

    private fun calculateIdealWeight() {
        val heightStr = binding.etHeightIW.text.toString()
        if (heightStr.isEmpty()) {
            Toast.makeText(this, "Please enter your height.", Toast.LENGTH_SHORT).show()
            return
        }

        val height = heightStr.toFloatOrNull()
        if (height == null || height <= 0) {
            Toast.makeText(this, "Please enter a valid, positive height.", Toast.LENGTH_SHORT).show()
            return
        }

        val heightInInches = if (isMetric) height / 2.54f else height

        if (heightInInches < 60) {
            Toast.makeText(this, "Formulas are most accurate for heights of 5 feet (60 inches) and above.", Toast.LENGTH_LONG).show()
            return
        }

        val inchesOver5Feet = heightInInches - 60
        val selectedFormulaIndex = binding.spinnerFormula.selectedItemPosition

        val idealWeightKg: Float = when (selectedFormulaIndex) {
            // J.D. Robinson Formula (1983)
            0 -> if (isMale) 52 + (1.9f * inchesOver5Feet) else 49 + (1.7f * inchesOver5Feet)
            // D.R. Miller Formula (1983)
            1 -> if (isMale) 56.2f + (1.41f * inchesOver5Feet) else 53.1f + (1.36f * inchesOver5Feet)
            // G.J. Hamwi Formula (1964)
            2 -> if (isMale) 48.0f + (2.7f * inchesOver5Feet) else 45.5f + (2.2f * inchesOver5Feet)
            // B.J. Devine Formula (1974)
            3 -> if (isMale) 50.0f + (2.3f * inchesOver5Feet) else 45.5f + (2.3f * inchesOver5Feet)
            else -> 0f
        }

        if (idealWeightKg > 0) {
            displayResult(idealWeightKg)
        }
    }

    private fun displayResult(weightInKg: Float) {
        val weightInLbs = weightInKg * 2.20462f
        val resultText = if (isMetric) {
            String.format("%.1f kg", weightInKg)
        } else {
            String.format("%.1f lbs", weightInLbs)
        }

        binding.tvResultIW.text = resultText
        binding.resultCardIW.visibility = View.VISIBLE
    }
}
