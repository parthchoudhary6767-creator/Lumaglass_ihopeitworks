# LumaGlass Keyboard

A privacy-first, offline native Android Input Method Editor (IME) built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Android InputMethodService**, **RenderEffect** frosted glass blur (Android 12+), and **DataStore Preferences**.

## Key Capabilities

- **Real Android IME Service (`LumaGlassImeService`)**: Works across Android text fields with `InputConnection` text insertion, selection-aware backspace & hold-to-repeat, adaptive Enter actions (`Search`, `Send`, `Next`, `Done`, `Go`), auto-capitalization, double-space period, long-press accents/alternatives, and IME switching.
- **Frosted Glass UI & Soft Typing Feedback**: Translucent layered keycaps with specular top highlights, subtle glass borders, spring-animated press scale and glow, and selective `RenderEffect` backdrop blur on Android 12+ (with gradient fallback on API 24–30).
- **10 Built-In Glass Themes + Color Studio**: Dark Glass, Light Glass, Midnight Blue, Aurora, Purple Mist, Emerald Glass, Rose Glass, Minimal Frost, Ocean, Sunset, plus full custom color pickers, dimension sliders, custom background photo support (via zero-permission Photo Picker), and JSON theme import/export.
- **10 Bundled Typography Styles**: Inter, Roboto, Poppins, Nunito, Montserrat, Lato, Open Sans, Manrope, Rubik, and Space Grotesk bundled locally in `app/src/main/res/font/` — plus custom `.ttf`/`.otf` import via Storage Access Framework.
- **Unicode Emoji Studio**: Searchable emoji panel across Recent, Favorites, Smileys, People, Animals, Food, Travel, Objects, Symbols, and Flags with skin-tone modifiers.
- **Offline Privacy Architecture**: Declares zero `INTERNET` permission, zero analytics, zero keystroke logging, and automatically pauses suggestions and clipboard preview inside password fields.
