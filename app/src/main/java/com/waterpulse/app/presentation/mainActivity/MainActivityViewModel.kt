package com.waterpulse.app.presentation.mainActivity

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModel
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sharedPreferencesRepository: SharedPreferencesRepository
) : ViewModel() {


    private val _showNotificationsAreOffDialog = MutableStateFlow(true)
    val showNotificationsAreOffDialog: StateFlow<Boolean> = _showNotificationsAreOffDialog.asStateFlow()

    fun setShowNotificationsAreOffDialog(showed: Boolean){
        _showNotificationsAreOffDialog.value = showed
    }
    init {
        loadAllAds()
    }

    private fun loadAllAds() {
        changeAppTheme()
    }

    private fun changeAppTheme() {
        val mode = sharedPreferencesRepository.getAppTheme()
        AppCompatDelegate.setDefaultNightMode(mode)
    }


}
