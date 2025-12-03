package com.example.myapplication

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.myapplication.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val maintain = intent.getIntExtra("maintain", -1)
        val mild = intent.getIntExtra("mild", -1) // FIXED: Corrected the typo here
        val oneLb = intent.getIntExtra("oneLb", -1)
        val extreme = intent.getIntExtra("extreme", -1)

        if (maintain >= 0) binding.tvMaintain.text = "$maintain"
        if (mild >= 0) binding.tvMild.text = "$mild Cal"
        if (oneLb >= 0) binding.tvOneLb.text = "$oneLb Cal"
        if (extreme >= 0) binding.tvExtreme.text = "$extreme Cal"

        binding.btnDone.setOnClickListener {
            finish()
        }
    }
}
