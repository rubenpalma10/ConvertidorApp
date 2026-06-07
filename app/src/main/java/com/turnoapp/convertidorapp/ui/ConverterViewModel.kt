package com.turnoapp.convertidorapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.turnoapp.convertidorapp.data.Currency
import com.turnoapp.convertidorapp.data.api.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Locale

data class ConverterUiState(
    val amount: String = "",
    val selectedCurrency: Currency = Currency.GTQ,
    val result: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ConverterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ConverterUiState())
    val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

    fun onAmountChange(newAmount: String) {
        _uiState.update { it.copy(amount = newAmount, result = null, errorMessage = null) }
    }

    fun onCurrencySelected(currency: Currency) {
        _uiState.update { it.copy(selectedCurrency = currency, result = null) }
    }

    fun convert() {
        val state = _uiState.value

        // Validar el monto antes de llamar a la API
        val amount = state.amount.trim().toDoubleOrNull()
        if (state.amount.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingrese un monto en dólares", result = null) }
            return
        }
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(errorMessage = "Ingrese un número válido mayor a 0", result = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, result = null) }
            try {
                val response = RetrofitClient.api.getRates()

                val rate = response.rates[state.selectedCurrency.code]
                if (response.result != "success" || rate == null) {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = "La API no devolvió la tasa de cambio")
                    }
                    return@launch
                }

                val converted = amount * rate
                val formatted = String.format(
                    Locale.US,
                    "%s %,.2f",
                    state.selectedCurrency.symbol,
                    converted
                )
                _uiState.update { it.copy(isLoading = false, result = formatted, errorMessage = null) }

            } catch (e: IOException) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Sin conexión a internet. Verifique su red.")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Error al obtener el tipo de cambio.")
                }
            }
        }
    }
}
