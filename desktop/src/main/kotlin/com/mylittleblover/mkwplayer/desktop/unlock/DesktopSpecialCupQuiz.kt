package com.mylittleblover.mkwplayer.desktop.unlock

/**
 * 10-question Special Cup Unlock Challenge mirrored from Android `SpecialCupQuiz`,
 * using the exact shared Android XML string keys localized in all 4 languages
 * (`en`, `zh-Hans`, `zh-Hant`, `ja`).
 */
data class DesktopQuizQuestion(
    val number: Int,
    val questionKey: String,
    val optionKeys: List<String>,
    val correctIndex: Int,
    val isFinalChallenge: Boolean = false,
)

object DesktopSpecialCupQuiz {
    val optionLetters = listOf("A", "B", "C", "D")

    val questions: List<DesktopQuizQuestion> = listOf(
        DesktopQuizQuestion(1, "quiz_q1_question", listOf("quiz_q1_a", "quiz_q1_b", "quiz_q1_c", "quiz_q1_d"), 2),
        DesktopQuizQuestion(2, "quiz_q2_question", listOf("quiz_q2_a", "quiz_q2_b", "quiz_q2_c", "quiz_q2_d"), 1),
        DesktopQuizQuestion(3, "quiz_q3_question", listOf("quiz_q3_a", "quiz_q3_b", "quiz_q3_c", "quiz_q3_d"), 0),
        DesktopQuizQuestion(4, "quiz_q4_question", listOf("quiz_q4_a", "quiz_q4_b", "quiz_q4_c", "quiz_q4_d"), 3),
        DesktopQuizQuestion(5, "quiz_q5_question", listOf("quiz_q5_a", "quiz_q5_b", "quiz_q5_c", "quiz_q5_d"), 2),
        DesktopQuizQuestion(6, "quiz_q6_question", listOf("quiz_q6_a", "quiz_q6_b", "quiz_q6_c", "quiz_q6_d"), 1),
        DesktopQuizQuestion(7, "quiz_q7_question", listOf("quiz_q7_a", "quiz_q7_b", "quiz_q7_c", "quiz_q7_d"), 3),
        DesktopQuizQuestion(8, "quiz_q8_question", listOf("quiz_q8_a", "quiz_q8_b", "quiz_q8_c", "quiz_q8_d"), 0),
        DesktopQuizQuestion(9, "quiz_q9_question", listOf("quiz_q9_a", "quiz_q9_b", "quiz_q9_c", "quiz_q9_d"), 2),
        DesktopQuizQuestion(10, "quiz_q10_question", listOf("quiz_q10_a", "quiz_q10_b", "quiz_q10_c", "quiz_q10_d"), 1, isFinalChallenge = true),
    )

    data class SessionState(
        val currentIndex: Int = 0,
        val wrongOptionIndex: Int? = null,
        val completed: Boolean = false,
    ) {
        val total: Int get() = questions.size
        val currentQuestion: DesktopQuizQuestion? get() = if (completed) null else questions.getOrNull(currentIndex)
        val progressFraction: Float get() = if (completed) 1f else currentIndex.toFloat() / total.toFloat()

        fun submitAnswer(optionIndex: Int): Pair<SessionState, Boolean> {
            val q = currentQuestion ?: return this to true
            if (optionIndex != q.correctIndex) {
                return copy(wrongOptionIndex = optionIndex) to false
            }
            val next = currentIndex + 1
            return if (next >= questions.size) {
                copy(currentIndex = questions.lastIndex, wrongOptionIndex = null, completed = true) to true
            } else {
                copy(currentIndex = next, wrongOptionIndex = null, completed = false) to false
            }
        }
    }
}
