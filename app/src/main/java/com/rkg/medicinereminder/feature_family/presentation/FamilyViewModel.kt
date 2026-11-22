package com.rkg.medicinereminder.feature_family.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rkg.medicinereminder.feature_family.domain.model.*
import com.rkg.medicinereminder.feature_family.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FamilyUiState(
    val isLoading: Boolean = true,
    val session: FamilySession? = null,
    val links: List<FamilyLink> = emptyList(),
    val invite: InviteCode? = null,
    val isBusy: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class FamilyViewModel @Inject constructor(
    observeSession: ObserveFamilySessionUseCase,
    private val registerUser: RegisterFamilyUserUseCase,
    private val createInvite: CreateInviteUseCase,
    private val acceptInvite: AcceptInviteUseCase,
    private val getLinks: GetFamilyLinksUseCase,
    private val unlinkMember: UnlinkFamilyMemberUseCase,
    private val deleteFamilyData: DeleteFamilyDataUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FamilyUiState())
    val uiState: StateFlow<FamilyUiState> = _uiState.asStateFlow()

    init {
        observeSession()
            .onEach { session ->
                _uiState.update {
                    it.copy(
                        session = session,
                        isLoading = false,
                        // Clear everything when the session disappears (e.g. data deleted).
                        links = if (session == null) emptyList() else it.links,
                        invite = if (session == null) null else it.invite
                    )
                }
                if (session != null) refreshLinks()
            }
            .launchIn(viewModelScope)
    }

    fun onRegister(role: FamilyRole, displayName: String) = launchBusy {
        registerUser(role, displayName).onFailure { showError(it) }
    }

    fun onCreateInvite() = launchBusy {
        createInvite()
            .onSuccess { invite -> _uiState.update { it.copy(invite = invite) } }
            .onFailure { showError(it) }
    }

    fun onAcceptInvite(code: String) = launchBusy {
        acceptInvite(code)
            .onSuccess { loadLinks() }
            .onFailure { showError(it) }
    }

    fun onUnlink(linkId: String) = launchBusy {
        unlinkMember(linkId)
            .onSuccess { loadLinks() }
            .onFailure { showError(it) }
    }

    fun onDeleteAccount() = launchBusy {
        // On success the stored session is cleared, so observeSession emits null
        // and the screen returns to the consent step automatically.
        deleteFamilyData().onFailure { showError(it) }
    }

    fun refreshLinks() {
        viewModelScope.launch { loadLinks() }
    }

    fun onErrorShown() = _uiState.update { it.copy(errorMessage = null) }

    private suspend fun loadLinks() {
        getLinks()
            .onSuccess { links -> _uiState.update { it.copy(links = links) } }
            .onFailure { showError(it) }
    }

    private fun launchBusy(block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            block()
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    private fun showError(e: Throwable) {
        _uiState.update { it.copy(errorMessage = e.message ?: "Something went wrong") }
    }
}