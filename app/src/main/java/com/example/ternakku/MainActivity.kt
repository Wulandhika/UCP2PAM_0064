package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakku.ui.theme.TernakkuTheme
import com.example.ternakku.uicontroller.PetaNavigasi
import com.example.ternakku.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val ternakApplication =
            application as TernakApplication

        val factory = ViewModelFactory(
            repository = ternakApplication
                .container.repositoryTernak,

            sessionManager = ternakApplication
                .sessionManager
        )

        setContent {

            TernakkuTheme {

                PetaNavigasi(
                    factory = factory
                )
            }
        }
    }
}