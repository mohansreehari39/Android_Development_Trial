package com.example.androiddevelopmenttrial

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.androiddevelopmenttrial.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.seeDetailsButton.setOnClickListener {
            startActivity(Intent(this, DetailsActivity::class.java))
        }
    }
}
