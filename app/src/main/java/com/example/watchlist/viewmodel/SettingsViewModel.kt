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

    fun setDarkTheme(value: Boolean) {
        viewModelScope.launch {
            repository.setDarkTheme(value)
        }
    }

    fun exportTo(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            _message.value = try {
                "Exported ${backup.exportTo(resolver, uri)} movies"
            } catch (e: Exception) {
                "Export failed: ${e.message}"
            }
        }
    }

    fun importFrom(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            _message.value = try {
                "Imported ${backup.importFrom(resolver, uri)} movies"
            } catch (e: Exception) {
                "Import failed: ${e.message}"
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}