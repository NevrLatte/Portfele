package com.kacper.portfele.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kacper.portfele.AppContainer
import com.kacper.portfele.data.network.NetworkMonitor
import com.kacper.portfele.data.repository.ExchangeRateRepository
import com.kacper.portfele.domain.model.LoadResult
import com.kacper.portfele.ui.common.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

class SettingsViewModel(
    private val repository: ExchangeRateRepository,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val isOnline: StateFlow<Boolean> =
        networkMonitor.isOnline.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.currentRates,
        isOnline,
        isRefreshing
    ) { rates, online, refreshing ->
        SettingsUiState(
            ratesUpdatedAt = rates?.fetchedAt?.format(UPDATED_FORMAT) ?: "jeszcze nie pobrano",
            isRefreshing = refreshing,
            isOffline = !online
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState(ratesUpdatedAt = "…"))

    fun refresh() {
        if (isRefreshing.value) return
        isRefreshing.value = true
        viewModelScope.launch {
            _message.value = when (val result = repository.refreshCurrentRates()) {
                is LoadResult.Success -> "Kursy zaktualizowane"
                is LoadResult.Error -> result.error.toUserMessage()
                LoadResult.Loading -> null
            }
            isRefreshing.value = false
        }
    }

    fun onMessageShown() {
        _message.value = null
    }

    companion object {
        private val UPDATED_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm")

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SettingsViewModel(container.exchangeRateRepository, container.networkMonitor)
            }
        }
    }
}
