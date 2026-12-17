package com.autogenie.inhaleexhale.platform

/** Speaks short voice prompts ("Inhale", "Exhale"). Implemented per platform. */
interface SpeechPlayer {
    fun speak(text: String)
    fun stop()
}
