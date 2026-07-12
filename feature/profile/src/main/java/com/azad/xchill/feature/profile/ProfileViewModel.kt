package com.azad.xchill.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azad.xchill.core.domain.model.User
import com.azad.xchill.core.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = userRepository.currentUser
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _eventFlow = MutableSharedFlow<ProfileEvent>()
    val eventFlow: SharedFlow<ProfileEvent> = _eventFlow.asSharedFlow()

    fun claimDailyReward() {
        viewModelScope.launch {
            userRepository.performDailyLoginReward()
                .onSuccess { coinsClaimed ->
                    _eventFlow.emit(ProfileEvent.ShowSnackbar("Claimed $coinsClaimed daily coins!"))
                }
                .onFailure { error ->
                    _eventFlow.emit(ProfileEvent.ShowSnackbar(error.message ?: "Failed to claim reward"))
                }
        }
    }

    fun buyPremium() {
        viewModelScope.launch {
            // Deduct 50 coins to unlock Premium subscription!
            userRepository.deductCoins(50)
                .onSuccess {
                    userRepository.updateSubscription("PREMIUM")
                    _eventFlow.emit(ProfileEvent.ShowSnackbar("Unlocked PREMIUM subscription!"))
                }
                .onFailure { error ->
                    _eventFlow.emit(ProfileEvent.ShowSnackbar(error.message ?: "Unlock failed"))
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
            _eventFlow.emit(ProfileEvent.LoggedOut)
        }
    }
}

sealed interface ProfileEvent {
    data class ShowSnackbar(val message: String) : ProfileEvent
    data object LoggedOut : ProfileEvent
}
