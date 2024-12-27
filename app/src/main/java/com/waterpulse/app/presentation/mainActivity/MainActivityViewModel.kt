package com.waterpulse.app.presentation.mainActivity

import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModel
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val sharedPreferencesRepository: SharedPreferencesRepository,
) : ViewModel() {

    init {
        val mode = getThemeMode()
        try {
            AppCompatDelegate.setDefaultNightMode(mode)

        }catch (e:Exception){
            Log.e("GET_THEME_EXCEPTION", e.toString())
        }
    }

     private fun getThemeMode(): Int {
        val appTheme = sharedPreferencesRepository.getAppTheme()
        return appTheme
    }
}