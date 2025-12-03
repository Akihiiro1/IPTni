package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class BodyTypeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_body_type)

        val etShoulder = findViewById<EditText>(R.id.etShoulder)
        val etBust = findViewById<EditText>(R.id.etBust)
        val etWaist = findViewById<EditText>(R.id.etWaist)
        val etHips = findViewById<EditText>(R.id.etHips)
        val btnCalc = findViewById<Button>(R.id.btnCalculateBT)
        val btnBack = findViewById<Button>(R.id.btnBackBT)
        val tvResult = findViewById<TextView>(R.id.tvResultBT)
        val tvComment = findViewById<TextView>(R.id.tvCommentBT)
        val resultLayout = findViewById<MaterialCardView>(R.id.resultLayoutBT)

        btnCalc.setOnClickListener {
            val shoulder = etShoulder.text.toString().toDoubleOrNull()
            val bust = etBust.text.toString().toDoubleOrNull()
            val waist = etWaist.text.toString().toDoubleOrNull()
            val hips = etHips.text.toString().toDoubleOrNull()

            if (shoulder == null || bust == null || waist == null || hips == null || shoulder <= 0 || bust <= 0 || waist <= 0 || hips <= 0) {
                Toast.makeText(this, "Please fill all fields with valid positive numbers", Toast.LENGTH_SHORT).show()
                resultLayout.visibility = View.GONE
                return@setOnClickListener
            }

            val bodyType = when {
                (bust / waist > 1.25 && hips / waist > 1.25) -> "Hourglass"
                (hips / bust > 1.05) -> "Pear"
                (bust / hips > 1.05) -> "Inverted Triangle"
                (waist / bust > 0.9 && waist / hips > 0.9) -> "Rectangle"
                else -> "Apple"
            }

            tvResult.text = "Your Body Type: $bodyType"

            val comment = when (bodyType) {
                "Hourglass" -> "Balanced shoulders and hips with a well-defined waist. Often considered the classic proportion."
                "Pear" -> "Wider hips compared to shoulders and bust. Common among women; exercise can focus on upper-body balance."
                "Inverted Triangle" -> "Broader shoulders and narrower hips. Often seen in athletes."
                "Rectangle" -> "Similar measurements across bust, waist, and hips. Add definition with waist-targeted workouts."
                "Apple" -> "Wider waist with slim legs and arms. Focus on core strength and balanced diet."
                else -> ""
            }

            tvComment.text = comment
            resultLayout.visibility = View.VISIBLE
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}