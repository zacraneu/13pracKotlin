package com.example.a13practika

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExchangeRateApp()
        }
    }
}

class ExchangeRateViewModel : ViewModel() {
    private val _rate = MutableStateFlow(91.25)
    val rate: StateFlow<Double> = _rate

    private val _previousRate = MutableStateFlow(91.25)
    val previousRate: StateFlow<Double> = _previousRate

    private val _lastUpdateTime = MutableStateFlow("18:38:45")
    val lastUpdateTime: StateFlow<String> = _lastUpdateTime

    init {
        viewModelScope.launch {
            while (true) {
                delay(5000)
                updateRate()
            }
        }
    }

    fun updateRate() {
        _previousRate.value = _rate.value
        val newRate = (90.5 + (Math.random() * 4.0 - 2.0)).toDouble()
        _rate.value = String.format("%.2f", newRate).toDouble()
        _lastUpdateTime.value = getCurrentTime()
    }

    private fun getCurrentTime(): String {
        val cal = Calendar.getInstance()
        return String.format(
            "%02d:%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            cal.get(Calendar.SECOND)
        )
    }
}

@Composable
fun ExchangeRateApp() {
    val viewModelInstance = remember { ExchangeRateViewModel() }
    val lightColorScheme = lightColorScheme(
        primary = Color(0xFF006687),
        background = Color.White,
        surface = Color.White
    )

    MaterialTheme(colorScheme = lightColorScheme) {
        ExchangeRateContent(viewModelInstance)
    }
}

@Composable
fun ExchangeRateContent(viewModel: ExchangeRateViewModel) {
    val rate by viewModel.rate.collectAsState()
    val previousRate by viewModel.previousRate.collectAsState()
    val lastUpdateTime by viewModel.lastUpdateTime.collectAsState()

    val isIncreasing = rate > previousRate
    val arrowColor = if (isIncreasing) Color(0xFF4CAF50) else Color(0xFFE53935)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(top = 56.dp, start = 24.dp, end = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.Top)
    ) {
        Text(
            text = "Курс USD → RUB",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            color = Color(0xFFE8E8E8),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(vertical = 48.dp, horizontal = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = String.format("%.2f", rate),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = " ₽",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                        Icon(
                            imageVector = if (isIncreasing) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = arrowColor,
                            modifier = Modifier
                                .size(32.dp)
                                .padding(start = 12.dp)
                        )
                    }
                }

                Text(
                    text = "Последнее обновление: $lastUpdateTime",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Button(
                onClick = {
                    viewModel.updateRate()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp)
                    .size(height = 48.dp, width = 200.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF006687)
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(
                    text = "Обновить сейчас",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}