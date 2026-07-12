package com.example.androiddevelopmenttrial;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.androiddevelopmenttrial.databinding.ActivityDetailsBinding;

public class DetailsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActivityDetailsBinding binding = ActivityDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
    }
}
