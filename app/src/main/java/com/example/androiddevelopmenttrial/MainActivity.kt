package com.example.androiddevelopmenttrial

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SplashScreen(onSeeDetails = {
                startActivity(Intent(this, DetailsActivity::class.java))
            })
        }
    }
}

@Composable
fun SplashScreen(onSeeDetails: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.splash_title),
            color = Color.White,
            fontSize = 30.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.splash_subtitle),
            color = SplashSubtitleText,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
        Button(onClick = onSeeDetails, modifier = Modifier.padding(top = 24.dp)) {
            Text(stringResource(R.string.see_details))
        }
    }
}
