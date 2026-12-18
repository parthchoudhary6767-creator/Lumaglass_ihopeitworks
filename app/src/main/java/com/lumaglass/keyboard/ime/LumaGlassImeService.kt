package com.lumaglass.keyboard.ime

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.lumaglass.keyboard.LumaGlassApplication
import com.lumaglass.keyboard.keyboard.EditorActionKind
import com.lumaglass.keyboard.keyboard.KeyAction
import com.lumaglass.keyboard.keyboard.KeyboardPage
import com.lumaglass.keyboard.keyboard.OfflineWordSuggester
import com.lumaglass.keyboard.keyboard.ShiftState
import com.lumaglass.keyboard.keyboard.ui.GlassKeyboardSurface
import com.lumaglass.keyboard.storage.KeyboardPreferencesRepository
import com.lumaglass.keyboard.theme.KeyboardLanguage
import com.lumaglass.keyboard.theme.KeyboardSettings
import com.lumaglass.keyboard.theme.OneHandedMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class LumaGlassImeService :
    InputMethodService(),
    LifecycleOwner,
    SavedStateRegistryOwner,
    ViewModelStoreOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var repository: KeyboardPreferencesRepository

    private var currentPage by mutableStateOf(KeyboardPage.ALPHA)
    private var shiftState by mutableStateOf(ShiftState.OFF)
    private var editorAction by mutableStateOf(EditorActionKind.ENTER)
    private var isPasswordField by mutableStateOf(false)
    private var currentWord by mutableStateOf("")
    private var suggestions by mutableStateOf(OfflineWordSuggester.suggest("", false))
    private var clipboardPreview by mutableStateOf<String?>(null)
    private var latestSettings by mutableStateOf(KeyboardSettings())
    private var lastSpaceTapMillis = 0L

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        repository = (application as LumaGlassApplication).preferencesRepository
        serviceScope.launch {
            repository.settingsFlow.collect { latestSettings = it }
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean {
        // Keep the target text field visible above the glass keyboard
        return false
    }

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        decorView?.setViewTreeLifecycleOwner(this)
        decorView?.setViewTreeSavedStateRegistryOwner(this)
        decorView?.setViewTreeViewModelStoreOwner(this)

        moveToLifecycleState(Lifecycle.State.STARTED)

        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@LumaGlassImeService)
            setViewTreeSavedStateRegistryOwner(this@LumaGlassImeService)
            setViewTreeViewModelStoreOwner(this@LumaGlassImeService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val settings by repository.settingsFlow.collectAsStateWithLifecycle(initialValue = latestSettings)
                GlassKeyboardSurface(
                    settings = settings,
                    page = currentPage,
                    shiftState = shiftState,
                    editorAction = editorAction,
                    suggestions = suggestions,
                    isPasswordField = isPasswordField,
                    clipboardPreview = clipboardPreview,
                    applyNavBarInsets = true,
                    onPressFeedback = { triggerKeyFeedback(settings) },
                    onKeyAction = { action -> handleKeyAction(action, settings) },
                    onAlternativeSelected = { alt -> commitCharacter(alt, settings) },
                    onSuggestionClick = { word -> applySuggestion(word) },
                    onEmojiSelected = { emoji -> insertEmoji(emoji) },
                    onToggleFavoriteEmoji = { emoji ->
                        serviceScope.launch { repository.toggleFavoriteEmoji(emoji) }
                    },
                    onSkinToneSelected = { tone ->
                        serviceScope.launch { repository.updateString("emojiSkinTone", tone) }
                    },
                    onPasteClipboard = { clip ->
                        currentInputConnection?.commitText(clip, 1)
                        currentPage = KeyboardPage.ALPHA
                    },
                    onCloseSubPanel = { currentPage = KeyboardPage.ALPHA },
                    onToggleOneHandedSide = {
                        val next = if (settings.oneHandedMode == OneHandedMode.LEFT) {
                            OneHandedMode.RIGHT
                        } else {
                            OneHandedMode.LEFT
                        }
                        serviceScope.launch { repository.updateString("oneHandedMode", next.name) }
                    },
                    onRestoreFullWidth = {
                        serviceScope.launch { repository.updateString("oneHandedMode", OneHandedMode.NONE.name) }
                    },
                )
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        moveToLifecycleState(Lifecycle.State.RESUMED)
        currentPage = KeyboardPage.ALPHA
        currentWord = ""

        val inputType = info?.inputType ?: InputType.TYPE_CLASS_TEXT
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        val inputClass = inputType and InputType.TYPE_MASK_CLASS

        isPasswordField = (inputClass == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            )) || (inputClass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)

        editorAction = when ((info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION) {
            EditorInfo.IME_ACTION_SEARCH -> EditorActionKind.SEARCH
            EditorInfo.IME_ACTION_SEND -> EditorActionKind.SEND
            EditorInfo.IME_ACTION_NEXT -> EditorActionKind.NEXT
            EditorInfo.IME_ACTION_DONE -> EditorActionKind.DONE
            EditorInfo.IME_ACTION_GO -> EditorActionKind.GO
            EditorInfo.IME_ACTION_PREVIOUS -> EditorActionKind.PREVIOUS
            else -> EditorActionKind.ENTER
        }

        if (inputClass == InputType.TYPE_CLASS_NUMBER || inputClass == InputType.TYPE_CLASS_PHONE) {
            currentPage = KeyboardPage.SYMBOLS_1
        }

        updateAutoCapitalization()
        refreshSuggestions()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        moveToLifecycleState(Lifecycle.State.STARTED)
        currentWord = ""
        clipboardPreview = null
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        refreshCurrentWordFromCursor()
        updateAutoCapitalization()
    }

    override fun onDestroy() {
        moveToLifecycleState(Lifecycle.State.DESTROYED)
        store.clear()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun moveToLifecycleState(target: Lifecycle.State) {
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.currentState = target
        }
    }

    private fun handleKeyAction(action: KeyAction, settings: KeyboardSettings) {
        val ic = currentInputConnection ?: return
        when (action) {
            is KeyAction.Text -> {
                val out = if (shiftState != ShiftState.OFF) action.value.uppercase() else action.value
                commitCharacter(out, settings)
            }

            KeyAction.Shift -> {
                shiftState = when (shiftState) {
                    ShiftState.OFF -> ShiftState.ON
                    ShiftState.ON -> ShiftState.OFF
                    ShiftState.CAPS_LOCK -> ShiftState.OFF
                }
            }

            KeyAction.ToggleCapsLock -> {
                shiftState = if (shiftState == ShiftState.CAPS_LOCK) ShiftState.OFF else ShiftState.CAPS_LOCK
            }

            KeyAction.Backspace -> performBackspace(ic)

            KeyAction.Space -> performSpace(ic, settings)

            KeyAction.Enter -> performEnter(ic)

            KeyAction.ToggleSymbols -> currentPage = KeyboardPage.SYMBOLS_1

            KeyAction.ToggleSymbolsMore -> currentPage = KeyboardPage.SYMBOLS_2

            KeyAction.ToggleAlpha -> currentPage = KeyboardPage.ALPHA

            KeyAction.ToggleEmoji -> {
                currentPage = if (currentPage == KeyboardPage.EMOJI) {
                    KeyboardPage.ALPHA
                } else {
                    KeyboardPage.EMOJI
                }
            }

            KeyAction.OpenClipboard -> {
                if (currentPage == KeyboardPage.CLIPBOARD) {
                    currentPage = KeyboardPage.ALPHA
                } else {
                    readClipboardOnDemand()
                    currentPage = KeyboardPage.CLIPBOARD
                }
            }

            KeyAction.SwitchLanguage -> {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                val switched = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    switchToNextInputMethod(false)
                } else {
                    @Suppress("DEPRECATION")
                    imm?.switchToNextInputMethod(window?.window?.attributes?.token, false) ?: false
                }
                if (!switched) {
                    val nextLang = if (settings.activeLanguage == KeyboardLanguage.EN_US) {
                        KeyboardLanguage.EN_GB
                    } else {
                        KeyboardLanguage.EN_US
                    }
                    serviceScope.launch { repository.updateString("activeLanguage", nextLang.name) }
                }
            }

            KeyAction.OpenSettings -> {
                val intent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
            }

            KeyAction.MicShortcut -> {
                Toast.makeText(
                    this,
                    "Offline keyboard: voice recording is disabled for privacy.",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun commitCharacter(charText: String, settings: KeyboardSettings) {
        val ic = currentInputConnection ?: return
        ic.commitText(charText, 1)

        if (charText.length == 1 && (charText[0].isLetterOrDigit() || charText[0] == '\'')) {
            currentWord += charText
        } else {
            currentWord = ""
        }

        if (shiftState == ShiftState.ON && charText.any { it.isLetter() }) {
            shiftState = ShiftState.OFF
        }
        if (settings.autoCapitalization && charText in listOf(".", "!", "?")) {
            updateAutoCapitalization()
        }
        refreshSuggestions()
    }

    private fun performBackspace(ic: InputConnection) {
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
            val deleteCount = if (before.length >= 2 && Character.isSurrogatePair(before[before.length - 2], before[before.length - 1])) {
                2
            } else {
                1
            }
            ic.deleteSurroundingText(deleteCount, 0)
        }
        if (currentWord.isNotEmpty()) {
            currentWord = currentWord.dropLast(1)
        } else {
            refreshCurrentWordFromCursor()
        }
        updateAutoCapitalization()
        refreshSuggestions()
    }

    private fun performSpace(ic: InputConnection, settings: KeyboardSettings) {
        val now = System.currentTimeMillis()
        if (settings.doubleSpacePeriod && now - lastSpaceTapMillis < 320L && currentWord.isEmpty()) {
            val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
            if (before.endsWith(" ") && before.length >= 2 && before[before.length - 2].isLetterOrDigit()) {
                ic.deleteSurroundingText(1, 0)
                ic.commitText(". ", 1)
                lastSpaceTapMillis = 0L
                updateAutoCapitalization()
                refreshSuggestions()
                return
            }
        }
        lastSpaceTapMillis = now
        ic.commitText(" ", 1)
        currentWord = ""
        updateAutoCapitalization()
        refreshSuggestions()
    }

    private fun performEnter(ic: InputConnection) {
        val info = currentInputEditorInfo
        val actionId = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        val isMultiLine = ((info?.inputType ?: 0) and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0

        if (!isMultiLine && actionId != EditorInfo.IME_ACTION_NONE && actionId != EditorInfo.IME_ACTION_UNSPECIFIED) {
            if (!ic.performEditorAction(actionId)) {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            }
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        }
        currentWord = ""
        refreshSuggestions()
    }

    private fun applySuggestion(word: String) {
        val ic = currentInputConnection ?: return
        if (currentWord.isNotEmpty()) {
            ic.deleteSurroundingText(currentWord.length, 0)
        }
        ic.commitText("$word ", 1)
        currentWord = ""
        if (shiftState == ShiftState.ON) {
            shiftState = ShiftState.OFF
        }
        refreshSuggestions()
    }

    private fun insertEmoji(emoji: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(emoji, 1)
        currentWord = ""
        serviceScope.launch { repository.recordEmojiUsed(emoji) }
        refreshSuggestions()
    }

    private fun refreshCurrentWordFromCursor() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(32, 0)?.toString().orEmpty()
        val token = before.takeLastWhile { it.isLetterOrDigit() || it == '\'' }
        currentWord = token
        refreshSuggestions()
    }

    private fun refreshSuggestions() {
        suggestions = OfflineWordSuggester.suggest(currentWord, isPasswordField)
    }

    private fun updateAutoCapitalization() {
        if (!latestSettings.autoCapitalization || shiftState == ShiftState.CAPS_LOCK) return
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo ?: return
        val caps = ic.getCursorCapsMode(info.inputType)
        shiftState = if (caps != 0) ShiftState.ON else ShiftState.OFF
    }

    private fun readClipboardOnDemand() {
        if (isPasswordField) {
            clipboardPreview = null
            return
        }
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val text = runCatching {
            cm?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()
        }.getOrNull()
        clipboardPreview = text?.takeIf { it.isNotBlank() }
    }

    private fun triggerKeyFeedback(settings: KeyboardSettings) {
        if (settings.hapticEnabled) {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                val amplitude = (settings.vibrationIntensity * 220f).toInt().coerceIn(15, 255)
                val duration = (10 + settings.vibrationIntensity * 16).toLong()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(duration)
                }
            }
        }
        if (settings.soundEnabled) {
            val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            am?.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 0.45f)
        }
    }
}
