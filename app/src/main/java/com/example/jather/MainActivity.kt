package com.example.jather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.PackageRepository
import com.example.jather.data.PlanRepository
import com.example.jather.data.SubscriptionRepository
import com.example.jather.data.UserRepository
import com.example.jather.navigation.AppNavigation
import com.example.jather.ui.theme.JatherTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserRepository.init(applicationContext)
        PlanRepository.init(applicationContext)
        PackageRepository.init(applicationContext)
        AppointmentRepository.init(applicationContext)
        SubscriptionRepository.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            JatherTheme {
                AppNavigation()
            }
        }
    }
}
