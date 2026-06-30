package com.pfcalculator.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pfcalculator.domain.engine.MaturityResult
import com.pfcalculator.domain.engine.PfEngine
import com.pfcalculator.domain.engine.WithdrawalResult
import com.pfcalculator.domain.model.UserPreferences
import com.pfcalculator.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MaturityInput(
    val monthlyBasicSalary: String = "30000",
    val employeePfPercent: String = "12",
    val employerPfPercent: String = "12",
    val yearsOfService: String = "20",
    val annualInterestRate: String = "8.25"
)

data class WithdrawalInput(
    val currentBalance: String = "500000",
    val yearsRemaining: String = "10",
    val monthlyContribution: String = "7200",
    val annualInterestRate: String = "8.25"
)

data class PfUiState(
    val maturityInput: MaturityInput = MaturityInput(),
    val withdrawalInput: WithdrawalInput = WithdrawalInput(),
    val maturityResult: MaturityResult? = null,
    val withdrawalResult: WithdrawalResult? = null
)

@HiltViewModel
class PfViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val prefs: StateFlow<UserPreferences> = preferencesRepository.getUserPreferences()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    private val _state = MutableStateFlow(PfUiState())
    val state: StateFlow<PfUiState> = _state.asStateFlow()

    init {
        recalculate()
    }

    fun updateMaturity(block: (MaturityInput) -> MaturityInput) {
        _state.update { it.copy(maturityInput = block(it.maturityInput)) }
        recalculateMaturity()
    }

    fun updateWithdrawal(block: (WithdrawalInput) -> WithdrawalInput) {
        _state.update { it.copy(withdrawalInput = block(it.withdrawalInput)) }
        recalculateWithdrawal()
    }

    fun setAds(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.updatePreferences { it.copy(adsEnabled = enabled) }
    }

    private fun recalculate() {
        recalculateMaturity()
        recalculateWithdrawal()
    }

    private fun recalculateMaturity() {
        val input = _state.value.maturityInput
        val salary = input.monthlyBasicSalary.toDoubleOrNull() ?: return _state.update { it.copy(maturityResult = null) }
        val employeePf = input.employeePfPercent.toDoubleOrNull() ?: return _state.update { it.copy(maturityResult = null) }
        val employerPf = input.employerPfPercent.toDoubleOrNull() ?: return _state.update { it.copy(maturityResult = null) }
        val years = input.yearsOfService.toIntOrNull() ?: return _state.update { it.copy(maturityResult = null) }
        val rate = input.annualInterestRate.toDoubleOrNull() ?: return _state.update { it.copy(maturityResult = null) }
        _state.update {
            it.copy(maturityResult = PfEngine.calculateMaturity(salary, employeePf, employerPf, years, rate))
        }
    }

    private fun recalculateWithdrawal() {
        val input = _state.value.withdrawalInput
        val balance = input.currentBalance.toDoubleOrNull() ?: return _state.update { it.copy(withdrawalResult = null) }
        val years = input.yearsRemaining.toIntOrNull() ?: return _state.update { it.copy(withdrawalResult = null) }
        val contribution = input.monthlyContribution.toDoubleOrNull() ?: return _state.update { it.copy(withdrawalResult = null) }
        val rate = input.annualInterestRate.toDoubleOrNull() ?: return _state.update { it.copy(withdrawalResult = null) }
        _state.update {
            it.copy(withdrawalResult = PfEngine.calculateWithdrawal(balance, years, contribution, rate))
        }
    }
}
