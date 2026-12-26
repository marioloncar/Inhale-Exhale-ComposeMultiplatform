package com.autogenie.inhaleexhale.domain.checkin

/** How the user feels right after a session. */
enum class CheckInFeeling(
    /** Fed to the exercise generator; worded so the keyword fallback also picks a sensible category. */
    internal val moodText: String?,
) {
    Calmer(moodText = null),
    Same(moodText = "I feel about the same, still a bit stressed"),
    StillTense(moodText = "I still feel tense and anxious"),
    Tired(moodText = "I feel tired and sluggish, I need some energy"),
}

object CheckIn {

    /**
     * The mood to generate a follow-up exercise for, or null when none is needed
     * (the session already helped). Mentions the finished exercise so the model
     * can suggest something different.
     */
    fun followUpMood(finishedTraining: String, feeling: CheckInFeeling): String? {
        val mood = feeling.moodText ?: return null
        return "$mood after doing $finishedTraining. Suggest a different exercise."
    }
}
