package com.lumaglass.keyboard.ime

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager

data class ImeSystemStatus(
    val isEnabled: Boolean,
    val isDefault: Boolean,
    val currentDefaultId: String?,
)

object ImeStatusHelper {

    fun queryStatus(context: Context): ImeSystemStatus {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val packageName = context.packageName
        val serviceClass = LumaGlassImeService::class.java.name

        val enabledList = runCatching { imm?.enabledInputMethodList.orEmpty() }.getOrDefault(emptyList())
        val isEnabled = enabledList.any { info ->
            info.packageName == packageName && info.serviceName == serviceClass
        } || enabledList.any { it.packageName == packageName }

        val defaultId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        }.getOrNull()

        val isDefault = !defaultId.isNullOrBlank() && (
            defaultId.startsWith("$packageName/") && defaultId.contains("LumaGlassImeService") ||
                defaultId.startsWith("$packageName/")
            )

        return ImeSystemStatus(
            isEnabled = isEnabled,
            isDefault = isDefault,
            currentDefaultId = defaultId,
        )
    }

    fun openInputMethodSettings(context: Context) {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun showInputMethodPicker(context: Context) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }
}
