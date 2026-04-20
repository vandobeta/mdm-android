package com.mdm.android.ui.screens.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mdm.android.domain.model.ManagedApp
import com.mdm.android.domain.usecase.BlockAppUseCase
import com.mdm.android.domain.usecase.GetManagedAppsUseCase
import com.mdm.android.domain.usecase.UnblockAppUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppsViewModel @Inject constructor(
    getManagedAppsUseCase: GetManagedAppsUseCase,
    private val blockAppUseCase: BlockAppUseCase,
    private val unblockAppUseCase: UnblockAppUseCase
) : ViewModel() {

    val apps: StateFlow<List<ManagedApp>> = getManagedAppsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleAppBlock(packageName: String, isBlocked: Boolean) {
        viewModelScope.launch {
            if (isBlocked) {
                unblockAppUseCase(packageName)
            } else {
                blockAppUseCase(packageName)
            }
        }
    }
}