package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }


        binding.cardBmi.setOnClickListener {
            val intent = Intent(this, BmiActivity::class.java)
            startActivity(intent)
        }

        binding.cardBodyFat.setOnClickListener {
            val intent = Intent(this, BodyFatActivity::class.java)
            startActivity(intent)
        }

        binding.cardIdealWeight.setOnClickListener {
            val intent = Intent(this, IdealWeightActivity::class.java)
            startActivity(intent)
        }

        binding.cardHealthLog.setOnClickListener {
            val intent = Intent(this, HealthLogActivity::class.java)
            startActivity(intent)
        }
    }
}
