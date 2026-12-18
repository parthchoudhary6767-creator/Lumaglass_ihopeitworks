package com.lumaglass.keyboard.emoji

enum class EmojiCategory(val label: String, val icon: String) {
    RECENT("Recent", "🕒"),
    FAVORITES("Favorites", "⭐"),
    SMILEYS("Smileys", "😀"),
    PEOPLE("People", "👋"),
    ANIMALS("Animals", "🦊"),
    FOOD("Food", "🍓"),
    TRAVEL("Travel", "✈️"),
    OBJECTS("Objects", "💡"),
    SYMBOLS("Symbols", "✨"),
    FLAGS("Flags", "🏁"),
}

enum class SkinTone(val modifier: String, val label: String, val preview: String) {
    DEFAULT("", "Default", "👋"),
    LIGHT("\uD83C\uDFFB", "Light", "👋🏻"),
    MEDIUM_LIGHT("\uD83C\uDFFC", "Med-Light", "👋🏼"),
    MEDIUM("\uD83C\uDFFD", "Medium", "👋🏽"),
    MEDIUM_DARK("\uD83C\uDFFE", "Med-Dark", "👋🏾"),
    DARK("\uD83C\uDFFF", "Dark", "👋🏿"),
}

data class EmojiEntry(
    val char: String,
    val name: String,
    val category: EmojiCategory,
    val supportsSkinTone: Boolean = false,
) {
    fun withSkinTone(toneModifier: String): String {
        if (!supportsSkinTone || toneModifier.isEmpty()) return char
        return char + toneModifier
    }
}

object EmojiCatalog {
    val entries: List<EmojiEntry> = listOf(
        // Smileys
        EmojiEntry("😀", "grinning happy smile", EmojiCategory.SMILEYS),
        EmojiEntry("😃", "smiley happy open mouth", EmojiCategory.SMILEYS),
        EmojiEntry("😄", "laughing happy eyes", EmojiCategory.SMILEYS),
        EmojiEntry("😁", "beaming grin", EmojiCategory.SMILEYS),
        EmojiEntry("😆", "laughing squint xd", EmojiCategory.SMILEYS),
        EmojiEntry("😅", "sweat smile relief", EmojiCategory.SMILEYS),
        EmojiEntry("🤣", "rofl rolling laughing", EmojiCategory.SMILEYS),
        EmojiEntry("😂", "joy tears laugh", EmojiCategory.SMILEYS),
        EmojiEntry("🙂", "slightly smiling", EmojiCategory.SMILEYS),
        EmojiEntry("😉", "wink flirt", EmojiCategory.SMILEYS),
        EmojiEntry("😊", "blush warm smile", EmojiCategory.SMILEYS),
        EmojiEntry("😇", "angel halo innocent", EmojiCategory.SMILEYS),
        EmojiEntry("🥰", "love hearts smiling", EmojiCategory.SMILEYS),
        EmojiEntry("😍", "heart eyes adore", EmojiCategory.SMILEYS),
        EmojiEntry("🤩", "star struck excited", EmojiCategory.SMILEYS),
        EmojiEntry("😘", "kiss blow heart", EmojiCategory.SMILEYS),
        EmojiEntry("😋", "yum delicious tongue", EmojiCategory.SMILEYS),
        EmojiEntry("😎", "cool sunglasses", EmojiCategory.SMILEYS),
        EmojiEntry("🤓", "nerd glasses geek", EmojiCategory.SMILEYS),
        EmojiEntry("🧐", "monocle inspect", EmojiCategory.SMILEYS),
        EmojiEntry("🤔", "thinking hmm", EmojiCategory.SMILEYS),
        EmojiEntry("🤫", "shushing quiet", EmojiCategory.SMILEYS),
        EmojiEntry("🤗", "hug warm", EmojiCategory.SMILEYS),
        EmojiEntry("😌", "relieved calm", EmojiCategory.SMILEYS),
        EmojiEntry("😴", "sleeping sleepy zzz", EmojiCategory.SMILEYS),
        EmojiEntry("🥳", "party celebrate", EmojiCategory.SMILEYS),
        EmojiEntry("🥺", "pleading puppy eyes", EmojiCategory.SMILEYS),
        EmojiEntry("😢", "cry sad tear", EmojiCategory.SMILEYS),
        EmojiEntry("😭", "sob crying loud", EmojiCategory.SMILEYS),
        EmojiEntry("😤", "triumph huff", EmojiCategory.SMILEYS),
        EmojiEntry("🤯", "mind blown shocked", EmojiCategory.SMILEYS),
        EmojiEntry("🫠", "melting face", EmojiCategory.SMILEYS),
        EmojiEntry("🫡", "salute respect", EmojiCategory.SMILEYS),
        EmojiEntry("🫶", "heart hands", EmojiCategory.SMILEYS, supportsSkinTone = true),

        // People
        EmojiEntry("👋", "wave hello bye", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🤚", "raised back hand", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🖐", "hand splayed", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("✋", "stop raised hand", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("👌", "ok perfect", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🤌", "pinched fingers", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("✌️", "peace victory", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🤞", "fingers crossed luck", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🤟", "love you gesture", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("👍", "thumbs up yes like", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("👎", "thumbs down no", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("👏", "clap applause", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🙌", "celebrate hands up", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🙏", "pray thanks please", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🤝", "handshake deal", EmojiCategory.PEOPLE),
        EmojiEntry("💪", "muscle strong flex", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("✍️", "writing hand", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🙋", "raising hand", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🤷", "shrug idk", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🤦", "facepalm", EmojiCategory.PEOPLE, supportsSkinTone = true),
        EmojiEntry("🧑‍💻", "developer coder tech", EmojiCategory.PEOPLE),
        EmojiEntry("👩‍🎨", "artist painter", EmojiCategory.PEOPLE),

        // Animals
        EmojiEntry("🐶", "dog puppy pet", EmojiCategory.ANIMALS),
        EmojiEntry("🐱", "cat kitty pet", EmojiCategory.ANIMALS),
        EmojiEntry("🦊", "fox clever", EmojiCategory.ANIMALS),
        EmojiEntry("🐻", "bear", EmojiCategory.ANIMALS),
        EmojiEntry("🐼", "panda", EmojiCategory.ANIMALS),
        EmojiEntry("🐨", "koala", EmojiCategory.ANIMALS),
        EmojiEntry("🦁", "lion king", EmojiCategory.ANIMALS),
        EmojiEntry("🐯", "tiger", EmojiCategory.ANIMALS),
        EmojiEntry("🦄", "unicorn magic", EmojiCategory.ANIMALS),
        EmojiEntry("🐝", "bee honey", EmojiCategory.ANIMALS),
        EmojiEntry("🦋", "butterfly", EmojiCategory.ANIMALS),
        EmojiEntry("🐢", "turtle slow", EmojiCategory.ANIMALS),
        EmojiEntry("🐬", "dolphin ocean", EmojiCategory.ANIMALS),
        EmojiEntry("🦉", "owl wise night", EmojiCategory.ANIMALS),
        EmojiEntry("🦅", "eagle", EmojiCategory.ANIMALS),
        EmojiEntry("🐧", "penguin", EmojiCategory.ANIMALS),
        EmojiEntry("🌸", "cherry blossom flower", EmojiCategory.ANIMALS),
        EmojiEntry("🌿", "herb leaf plant", EmojiCategory.ANIMALS),
        EmojiEntry("🌊", "ocean wave water", EmojiCategory.ANIMALS),
        EmojiEntry("🌙", "crescent moon night", EmojiCategory.ANIMALS),
        EmojiEntry("☀️", "sun bright", EmojiCategory.ANIMALS),
        EmojiEntry("❄️", "snowflake frost ice", EmojiCategory.ANIMALS),

        // Food
        EmojiEntry("🍎", "apple red fruit", EmojiCategory.FOOD),
        EmojiEntry("🍓", "strawberry berry", EmojiCategory.FOOD),
        EmojiEntry("🥑", "avocado", EmojiCategory.FOOD),
        EmojiEntry("🍕", "pizza slice", EmojiCategory.FOOD),
        EmojiEntry("🍔", "burger", EmojiCategory.FOOD),
        EmojiEntry("🌮", "taco", EmojiCategory.FOOD),
        EmojiEntry("🍣", "sushi", EmojiCategory.FOOD),
        EmojiEntry("🍜", "ramen noodles", EmojiCategory.FOOD),
        EmojiEntry("🥐", "croissant bakery", EmojiCategory.FOOD),
        EmojiEntry("🍪", "cookie", EmojiCategory.FOOD),
        EmojiEntry("🍩", "donut", EmojiCategory.FOOD),
        EmojiEntry("🍰", "cake dessert", EmojiCategory.FOOD),
        EmojiEntry("🍦", "ice cream", EmojiCategory.FOOD),
        EmojiEntry("☕", "coffee espresso", EmojiCategory.FOOD),
        EmojiEntry("🍵", "matcha green tea", EmojiCategory.FOOD),
        EmojiEntry("🧋", "boba bubble tea", EmojiCategory.FOOD),
        EmojiEntry("🥂", "cheers champagne", EmojiCategory.FOOD),

        // Travel
        EmojiEntry("✈️", "airplane flight travel", EmojiCategory.TRAVEL),
        EmojiEntry("🚀", "rocket launch space", EmojiCategory.TRAVEL),
        EmojiEntry("🚗", "car drive", EmojiCategory.TRAVEL),
        EmojiEntry("🚆", "train rail", EmojiCategory.TRAVEL),
        EmojiEntry("🚲", "bicycle bike", EmojiCategory.TRAVEL),
        EmojiEntry("⛵", "sailboat", EmojiCategory.TRAVEL),
        EmojiEntry("🏝️", "island beach", EmojiCategory.TRAVEL),
        EmojiEntry("🏔️", "mountain snow", EmojiCategory.TRAVEL),
        EmojiEntry("🏙️", "city skyline", EmojiCategory.TRAVEL),
        EmojiEntry("🗺️", "map world", EmojiCategory.TRAVEL),
        EmojiEntry("🧭", "compass navigate", EmojiCategory.TRAVEL),
        EmojiEntry("⛺", "camping tent", EmojiCategory.TRAVEL),
        EmojiEntry("🌅", "sunrise", EmojiCategory.TRAVEL),
        EmojiEntry("🌌", "milky way galaxy", EmojiCategory.TRAVEL),

        // Objects
        EmojiEntry("💡", "lightbulb idea", EmojiCategory.OBJECTS),
        EmojiEntry("⌨️", "keyboard type", EmojiCategory.OBJECTS),
        EmojiEntry("📱", "phone mobile", EmojiCategory.OBJECTS),
        EmojiEntry("💻", "laptop computer", EmojiCategory.OBJECTS),
        EmojiEntry("🎧", "headphones music", EmojiCategory.OBJECTS),
        EmojiEntry("📷", "camera photo", EmojiCategory.OBJECTS),
        EmojiEntry("🎨", "palette art design", EmojiCategory.OBJECTS),
        EmojiEntry("📚", "books read", EmojiCategory.OBJECTS),
        EmojiEntry("📝", "memo note write", EmojiCategory.OBJECTS),
        EmojiEntry("🔒", "lock secure privacy", EmojiCategory.OBJECTS),
        EmojiEntry("🔑", "key", EmojiCategory.OBJECTS),
        EmojiEntry("💎", "gem diamond glass", EmojiCategory.OBJECTS),
        EmojiEntry("🪄", "magic wand", EmojiCategory.OBJECTS),
        EmojiEntry("🔔", "bell notification", EmojiCategory.OBJECTS),
        EmojiEntry("📅", "calendar date", EmojiCategory.OBJECTS),
        EmojiEntry("🎁", "gift present", EmojiCategory.OBJECTS),

        // Symbols
        EmojiEntry("✨", "sparkles magic shine", EmojiCategory.SYMBOLS),
        EmojiEntry("🔥", "fire hot lit", EmojiCategory.SYMBOLS),
        EmojiEntry("❤️", "red heart love", EmojiCategory.SYMBOLS),
        EmojiEntry("🩵", "light blue heart glass", EmojiCategory.SYMBOLS),
        EmojiEntry("💜", "purple heart", EmojiCategory.SYMBOLS),
        EmojiEntry("🤍", "white heart", EmojiCategory.SYMBOLS),
        EmojiEntry("💯", "100 percent", EmojiCategory.SYMBOLS),
        EmojiEntry("⭐", "star favorite", EmojiCategory.SYMBOLS),
        EmojiEntry("⚡", "lightning bolt fast", EmojiCategory.SYMBOLS),
        EmojiEntry("✅", "check done", EmojiCategory.SYMBOLS),
        EmojiEntry("❌", "cross cancel", EmojiCategory.SYMBOLS),
        EmojiEntry("❗", "exclamation", EmojiCategory.SYMBOLS),
        EmojiEntry("❓", "question", EmojiCategory.SYMBOLS),
        EmojiEntry("♾️", "infinity", EmojiCategory.SYMBOLS),
        EmojiEntry("🎵", "music note", EmojiCategory.SYMBOLS),
        EmojiEntry("💬", "speech bubble chat", EmojiCategory.SYMBOLS),
        EmojiEntry("🫧", "bubbles glass", EmojiCategory.SYMBOLS),

        // Flags
        EmojiEntry("🏁", "checkered flag finish", EmojiCategory.FLAGS),
        EmojiEntry("🚩", "flag", EmojiCategory.FLAGS),
        EmojiEntry("🇺🇸", "united states usa flag", EmojiCategory.FLAGS),
        EmojiEntry("🇬🇧", "united kingdom uk flag", EmojiCategory.FLAGS),
        EmojiEntry("🇨🇦", "canada flag", EmojiCategory.FLAGS),
        EmojiEntry("🇯🇵", "japan flag", EmojiCategory.FLAGS),
        EmojiEntry("🇩🇪", "germany flag", EmojiCategory.FLAGS),
        EmojiEntry("🇫🇷", "france flag", EmojiCategory.FLAGS),
        EmojiEntry("🇮🇳", "india flag", EmojiCategory.FLAGS),
        EmojiEntry("🇧🇷", "brazil flag", EmojiCategory.FLAGS),
        EmojiEntry("🇦🇺", "australia flag", EmojiCategory.FLAGS),
        EmojiEntry("🇰🇷", "south korea flag", EmojiCategory.FLAGS),
    )

    fun forCategory(
        category: EmojiCategory,
        recent: List<String>,
        favorites: List<String>,
        skinTone: String,
    ): List<String> {
        return when (category) {
            EmojiCategory.RECENT -> recent
            EmojiCategory.FAVORITES -> favorites
            else -> entries.filter { it.category == category }.map { it.withSkinTone(skinTone) }
        }
    }

    fun search(query: String, skinTone: String): List<String> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return entries
            .filter { it.name.contains(q) || it.char == q }
            .map { it.withSkinTone(skinTone) }
    }
}
