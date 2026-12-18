package com.lumaglass.keyboard.keyboard

object OfflineWordSuggester {

    private val commonWords = listOf(
        "the", "that", "this", "there", "their", "they", "them", "then", "these", "those",
        "thank", "thanks", "think", "things", "thing", "through", "though", "thought",
        "and", "are", "about", "after", "again", "always", "almost", "already", "also", "around",
        "you", "your", "yours", "you're", "yeah", "yes", "yesterday", "yet",
        "for", "from", "first", "find", "fine", "feel", "friends", "friendly", "friday",
        "with", "what", "when", "where", "which", "while", "will", "would", "work", "world", "welcome",
        "have", "has", "had", "here", "hello", "help", "home", "hope", "happy", "hour", "hours",
        "just", "know", "keep", "kind", "keyboard", "lumaglass",
        "like", "love", "look", "looking", "looks", "little", "long", "later", "lunch", "learn",
        "make", "made", "many", "more", "most", "much", "morning", "meeting", "message", "minutes",
        "need", "never", "next", "nice", "night", "nothing", "now", "new", "notes",
        "one", "only", "other", "our", "out", "over", "okay", "ok", "open", "offline",
        "please", "people", "part", "place", "plan", "plans", "pretty", "privacy", "project",
        "really", "right", "ready", "remember", "reply", "review", "running",
        "see", "seen", "some", "something", "someone", "soon", "sorry", "sure", "send", "sending", "sounds",
        "time", "today", "tomorrow", "tonight", "together", "take", "taking", "tell", "text", "typing",
        "very", "want", "wanted", "was", "were", "way", "well", "week", "weekend", "write", "writing",
        "good", "great", "going", "got", "get", "getting", "give", "glad", "glass",
        "can", "can't", "could", "come", "coming", "cool", "check", "checking", "chat",
        "be", "been", "because", "before", "best", "better", "between", "back", "busy",
        "do", "does", "didn't", "don't", "done", "day", "days", "design", "dark", "light",
        "i", "i'm", "i'll", "i've", "it", "it's", "in", "into", "is", "isn't",
        "awesome", "amazing", "android", "app", "actually", "almost", "afternoon",
    )

    private val defaultStarters = listOf("Hey", "Sounds good", "Thanks", "On my way")

    fun suggest(
        currentWord: String,
        isPasswordField: Boolean = false,
    ): List<String> {
        if (isPasswordField) return emptyList()
        val trimmed = currentWord.trim()
        if (trimmed.isEmpty()) return defaultStarters
        val lower = trimmed.lowercase()
        val matches = commonWords
            .asSequence()
            .filter { it.startsWith(lower) && it != lower }
            .take(3)
            .toMutableList()

        if (trimmed.first().isUpperCase()) {
            for (i in matches.indices) {
                matches[i] = matches[i].replaceFirstChar { it.uppercaseChar() }
            }
        }
        return if (matches.isEmpty()) listOf(trimmed) else matches
    }
}
