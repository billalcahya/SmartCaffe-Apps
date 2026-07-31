package com.smartcaffe.smartcaffe.feature.auth.presentation

import androidx.lifecycle.ViewModel
import com.smartcaffe.smartcaffe.core.data.local.TokenDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    suspend fun checkIsLoggedIn(): Boolean {
        val token = tokenDataStore.getToken()
        return !token.isNullOrBlank()
    }
}
