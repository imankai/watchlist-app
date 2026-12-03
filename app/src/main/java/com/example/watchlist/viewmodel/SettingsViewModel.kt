package com.example.watchlist.viewmodel

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watchlist.data.backup.BackupRepository
import com.example.watchlist.data.local.LocalMovieRepository
import com.example.watchlist.data.local.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SettingsRepository = SettingsRepository.instance,
    private val backup: BackupRepository = BackupRepository(LocalMovieRepository.instance)
) : ViewModel() {

    val darkTheme: StateFlow<Boolean> = repository.darkTheme
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Одноразовое сообщение для пользователя (показывается в Snackbar)
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun setDarkTheme(value: Boolean) {
        viewModelScope.launch {
            repository.setDarkTheme(value)
        }
    }

    fun exportTo(resolver: ContentResolver, uri: Uri) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            try {
                _message.value = "Exported ${backup.exportTo(resolver, uri)} movies"
            } catch (e: Exception) {
                _message.value = "Export failed: ${e.message}"
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun importFrom(resolver: ContentResolver, uri: Uri) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            try {
                _message.value = "Imported ${backup.importFrom(resolver, uri)} movies"
            } catch (e: Exception) {
                _message.value = "Import failed: ${e.message}"
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}