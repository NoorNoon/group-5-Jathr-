package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.BookingCheckoutStore
import com.example.jather.data.PackageRepository
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.model.SubscriptionPackage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PackagesUiState(
    val isLoading: Boolean = true,
    val packages: List<SubscriptionPackage> = emptyList(),
    val selectedPackageId: String = "standard"
)

class PackagesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PackageRepository(
        JathrDatabase.getInstance(application).subscriptionPackageDao()
    )

    private val _uiState = MutableStateFlow(PackagesUiState())
    val uiState: StateFlow<PackagesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultPackages()
            repository.observePackages().collect { packageList ->
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        packages = packageList
                    )
                }
            }
        }
    }

    fun onSelectPackage(packageId: String) {
        _uiState.update { it.copy(selectedPackageId = packageId) }
    }

    fun onSubscribeClick(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        val selectedPkg = currentState.packages.find { it.id == currentState.selectedPackageId }
            ?: currentState.packages.firstOrNull()
        if (selectedPkg != null) {
            BookingCheckoutStore.selectPackage(selectedPkg)
            onSuccess()
        }
    }
}
