package com.lumaglass.keyboard

import android.app.Application
import com.lumaglass.keyboard.storage.KeyboardPreferencesRepository

class LumaGlassApplication : Application() {
    val preferencesRepository: KeyboardPreferencesRepository by lazy {
        KeyboardPreferencesRepository(this)
    }
}
