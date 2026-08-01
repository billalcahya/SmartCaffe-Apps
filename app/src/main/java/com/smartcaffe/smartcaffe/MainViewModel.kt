package com.smartcaffe.smartcaffe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.data.local.TokenDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    tokenDataStore: TokenDataStore
) : ViewModel() {

    val tokenState: StateFlow<String?> = tokenDataStore.tokenFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = INITIAL_LOADING
        )

    companion object {
        const val INITIAL_LOADING = "__INITIAL_LOADING__"
    }
}
