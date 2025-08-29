package com.example.scanmark.omr

enum class OmrLabelSet { ENGLISH, BANGLA, NUMERIC }

fun OmrLabelSet.labels(options: Int): List<String> = when (this) {
    OmrLabelSet.ENGLISH -> ('a'..'z').take(options).map { it.toString() }
    OmrLabelSet.BANGLA  -> listOf("ক","খ","গ","ঘ","ঙ","চ","ছ","জ","ঝ","ঞ","ট","ঠ","ড","ঢ","ণ").take(options)
    OmrLabelSet.NUMERIC -> (1..options).map { it.toString() }
}

data class OmrPreferences(
    val instituteName: String? = null,
    val examName: String? = null,
    val className: String? = null,
    val subjectName: String? = null,
    val timeText: String? = null,
    val totalMarks: Int? = null,
    val examNote: String? = null,
    val questions: Int,
    val optionsPerQuestion: Int,
    val labelSet: OmrLabelSet,
    val maxColumns: Int = 3,
    val marksPerQuestion: Float? = null,
    val negativePerWrong: Float? = null,
    val passLimit: Float? = null,
    val invigilatorName: String? = null,
    val showDate: Boolean = true,
    val showObtainedMarksBox: Boolean = true,
    val footerNote: String? = null,
)

fun OmrPreferences.effectiveMarksPerQ(): Float =
    marksPerQuestion ?: (totalMarks?.toFloat()?.div(questions) ?: 1f)

fun OmrPreferences.totalMarksComputed(): Float =
    totalMarks?.toFloat() ?: (effectiveMarksPerQ() * questions)
