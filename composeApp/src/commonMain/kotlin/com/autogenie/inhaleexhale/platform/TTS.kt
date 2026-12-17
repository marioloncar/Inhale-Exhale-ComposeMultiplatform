package com.autogenie.inhaleexhale.platform

expect object TTS {
    fun initialize(platformContext: Any? = null)
    fun speak(text: String)
    fun stop()
}