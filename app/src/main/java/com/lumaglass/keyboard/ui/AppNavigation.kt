package com.lumaglass.keyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lumaglass.keyboard.animation.LumaGlassMotion
import com.lumaglass.keyboard.ui.screens.AboutScreen
import com.lumaglass.keyboard.ui.screens.AnimationSettingsScreen
import com.lumaglass.keyboard.ui.screens.AppRoutes
import com.lumaglass.keyboard.ui.screens.CustomizationScreen
import com.lumaglass.keyboard.ui.screens.EmojiSettingsScreen
import com.lumaglass.keyboard.ui.screens.EnableKeyboardScreen
import com.lumaglass.keyboard.ui.screens.FontSelectionScreen
import com.lumaglass.keyboard.ui.screens.HapticSettingsScreen
import com.lumaglass.keyboard.ui.screens.HomeDashboardScreen
import com.lumaglass.keyboard.ui.screens.ImportExportScreen
import com.lumaglass.keyboard.ui.screens.KeyboardTestScreen
import com.lumaglass.keyboard.ui.screens.LayoutSettingsScreen
import com.lumaglass.keyboard.ui.screens.PrivacyScreen
import com.lumaglass.keyboard.ui.screens.SetDefaultKeyboardScreen
import com.lumaglass.keyboard.ui.screens.ThemesScreen
import com.lumaglass.keyboard.ui.screens.TypingPreferencesScreen
import com.lumaglass.keyboard.ui.screens.WelcomeScreen

private const val ROUTE_SIZE_CUSTOMIZER = "size_customizer"

@Composable
fun LumaGlassAppRoot(
    viewModel: LumaGlassViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val imeStatus by viewModel.imeStatus.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshImeStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBannerMessage()
        }
    }

    val isDefaultActive = imeStatus.isEnabled && imeStatus.isDefault
    val startDest = if (isDefaultActive) AppRoutes.DASHBOARD else AppRoutes.WELCOME

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF111215))
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            NavHost(
                navController = navController,
                startDestination = startDest,
                enterTransition = { LumaGlassMotion.panelEnter(settings.animationIntensity) },
                exitTransition = { LumaGlassMotion.panelExit(settings.animationIntensity) },
            ) {
                composable(AppRoutes.WELCOME) {
                    WelcomeScreen(
                        settings = settings,
                        imeStatus = imeStatus,
                        onContinueToDashboard = {
                            viewModel.updateBoolean("hasCompletedOnboarding", true)
                            navController.navigate(AppRoutes.DASHBOARD) {
                                popUpTo(AppRoutes.WELCOME) { inclusive = true }
                            }
                        },
                        onOpenSizeCustomization = {
                            navController.navigate(ROUTE_SIZE_CUSTOMIZER)
                        },
                        onRefreshStatus = viewModel::refreshImeStatus,
                    )
                }

                composable(ROUTE_SIZE_CUSTOMIZER) {
                    CustomizationScreen(
                        settings = settings,
                        sizeOnlyMode = true,
                        onBack = { navController.popBackStack() },
                        onUpdateFloat = viewModel::updateFloat,
                        onUpdateBoolean = viewModel::updateBoolean,
                        onUpdateString = viewModel::updateString,
                        onUpdateThemeColor = viewModel::updateActiveThemeColor,
                        onApplyKeyboardTypePreset = viewModel::applyKeyboardTypePreset,
                        onApplyKeycapShape = viewModel::applyKeycapShape,
                        onPickBackgroundImage = viewModel::saveCustomBackgroundImage,
                        onSelectSavedBackground = viewModel::selectSavedCustomBackground,
                        onDeleteSavedBackground = viewModel::deleteSavedCustomBackground,
                        onSaveCustomProfile = viewModel::saveCustomProfile,
                        onApplyCustomProfile = viewModel::applyCustomProfile,
                        onDeleteCustomProfile = viewModel::deleteCustomProfile,
                    )
                }

                composable(AppRoutes.DASHBOARD) {
                    HomeDashboardScreen(
                        settings = settings,
                        imeStatus = imeStatus,
                        onSelectTheme = viewModel::selectTheme,
                        onApplyKeyboardTypePreset = viewModel::applyKeyboardTypePreset,
                        onApplyCustomProfile = viewModel::applyCustomProfile,
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable(AppRoutes.ENABLE_KEYBOARD) {
                    EnableKeyboardScreen(
                        imeStatus = imeStatus,
                        onBack = { navController.popBackStack() },
                        onContinueToDefaultPicker = { navController.navigate(AppRoutes.SET_DEFAULT) },
                        onRefreshStatus = viewModel::refreshImeStatus,
                    )
                }

                composable(AppRoutes.SET_DEFAULT) {
                    SetDefaultKeyboardScreen(
                        imeStatus = imeStatus,
                        onBack = { navController.popBackStack() },
                        onGoToTestKeyboard = { navController.navigate(AppRoutes.KEYBOARD_TEST) },
                        onRefreshStatus = viewModel::refreshImeStatus,
                    )
                }

                composable(AppRoutes.KEYBOARD_TEST) {
                    KeyboardTestScreen(
                        imeStatus = imeStatus,
                        onBack = { navController.popBackStack() },
                        onOpenPicker = viewModel::refreshImeStatus,
                    )
                }

                composable(AppRoutes.THEMES) {
                    ThemesScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onSelectTheme = viewModel::selectTheme,
                        onSaveNewCustom = viewModel::saveCustomTheme,
                        onRenameCustom = viewModel::renameCustomTheme,
                        onDuplicateTheme = viewModel::duplicateTheme,
                        onDeleteCustom = viewModel::deleteCustomTheme,
                        onResetThemes = viewModel::resetThemes,
                        onOpenCustomizer = { navController.navigate(AppRoutes.CUSTOMIZATION) },
                    )
                }

                composable(AppRoutes.CUSTOMIZATION) {
                    CustomizationScreen(
                        settings = settings,
                        sizeOnlyMode = false,
                        onBack = { navController.popBackStack() },
                        onUpdateFloat = viewModel::updateFloat,
                        onUpdateBoolean = viewModel::updateBoolean,
                        onUpdateString = viewModel::updateString,
                        onUpdateThemeColor = viewModel::updateActiveThemeColor,
                        onApplyKeyboardTypePreset = viewModel::applyKeyboardTypePreset,
                        onApplyKeycapShape = viewModel::applyKeycapShape,
                        onPickBackgroundImage = viewModel::saveCustomBackgroundImage,
                        onSelectSavedBackground = viewModel::selectSavedCustomBackground,
                        onDeleteSavedBackground = viewModel::deleteSavedCustomBackground,
                        onSaveCustomProfile = viewModel::saveCustomProfile,
                        onApplyCustomProfile = viewModel::applyCustomProfile,
                        onDeleteCustomProfile = viewModel::deleteCustomProfile,
                    )
                }

                composable(AppRoutes.FONTS) {
                    FontSelectionScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onSelectFont = viewModel::selectFont,
                        onUpdateFontSize = { viewModel.updateFloat("fontSizeSp", it) },
                        onUpdateFontWeight = { viewModel.updateInt("fontWeightValue", it) },
                        onImportFont = viewModel::importFont,
                        onResetFont = viewModel::resetFont,
                    )
                }

                composable(AppRoutes.EMOJI_SETTINGS) {
                    EmojiSettingsScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onUpdateFloat = viewModel::updateFloat,
                        onUpdateString = viewModel::updateString,
                        onClearHistory = viewModel::clearEmojiHistory,
                    )
                }

                composable(AppRoutes.LAYOUT_SETTINGS) {
                    LayoutSettingsScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onUpdateBoolean = viewModel::updateBoolean,
                        onUpdateString = viewModel::updateString,
                    )
                }

                composable(AppRoutes.TYPING_PREFS) {
                    TypingPreferencesScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onUpdateBoolean = viewModel::updateBoolean,
                    )
                }

                composable(AppRoutes.ANIMATION_SETTINGS) {
                    AnimationSettingsScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onUpdateFloat = viewModel::updateFloat,
                        onUpdateBoolean = viewModel::updateBoolean,
                    )
                }

                composable(AppRoutes.HAPTIC_SETTINGS) {
                    HapticSettingsScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onUpdateFloat = viewModel::updateFloat,
                        onUpdateBoolean = viewModel::updateBoolean,
                    )
                }

                composable(AppRoutes.PRIVACY) {
                    PrivacyScreen(
                        onBack = { navController.popBackStack() },
                        onResetAllSettings = viewModel::resetAllSettings,
                    )
                }

                composable(AppRoutes.IMPORT_EXPORT) {
                    ImportExportScreen(
                        settings = settings,
                        exportJsonProvider = viewModel::exportActiveThemeJson,
                        onImportJson = viewModel::importThemeJson,
                        onPostMessage = viewModel::postMessage,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(AppRoutes.ABOUT) {
                    AboutScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
