package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.session.SessionManager

class ViewModelFactory(
    private val repository: RepositoryTernak,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                AuthViewModel::class.java
            )
        ) {

            return AuthViewModel(
                repository,
                sessionManager
            ) as T
        }

        if (modelClass.isAssignableFrom(
                HewanViewModel::class.java
            )
        ) {

            return HewanViewModel(
                repository,
                sessionManager
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}