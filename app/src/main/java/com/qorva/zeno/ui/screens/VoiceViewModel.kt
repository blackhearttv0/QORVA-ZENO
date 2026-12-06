package com.qorva.zeno.ui.screens

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qorva.zeno.voice.VoiceManager
import com.qorva.zeno.voice.VoiceUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class VoiceViewModel @Inject constructor(
    val voiceManager: VoiceManager
) : ViewModel() {

    val uiState: StateFlow<VoiceUiState> = voiceManager.uiState

    fun refreshPermission(context: Context) {
        val granted = ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        voiceManager.updatePermissionState(granted)
    }

    fun onPermissionResult(granted: Boolean) {
        voiceManager.updatePermissionState(granted)
        if (!granted) {
            // error state handled by VoiceManager when trying to start
        }
    }

    fun startListening() {
        voiceManager.startListening()
    }

    fun stopListening() {
        voiceManager.stopListening()
    }

    fun speak(text: String) {
        viewModelScope.launch {
            voiceManager.speak(text)
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.destroy()
    }
}
