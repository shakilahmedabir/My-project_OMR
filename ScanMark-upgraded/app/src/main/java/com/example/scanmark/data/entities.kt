package com.example.scanmark.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity data class Exam(
    @PrimaryKey val examId: String,
    val subject: String,
    val version: Int,
    val questions: Int,
    val options: Int,
    val createdAt: Long
)

@Entity data class Student(
    @PrimaryKey val studentId: String,
    val name: String?,
    val clazz: String?
)

@Entity(primaryKeys = ["examId","qNo"])
data class AnswerKey(val examId: String, val qNo: Int, val correct: Int)

@Entity(primaryKeys = ["examId","studentId"])
data class ScanResult(
    val examId: String,
    val studentId: String,
    val capturedAt: Long,
    val correct: Int,
    val wrong: Int,
    val blank: Int,
    val total: Int,
    val pass: Boolean,
    val rawJson: String
)

@Entity
data class OmrTemplate(
    @PrimaryKey val templateId: String,
    val name: String,
    val prefsJson: String,
    val createdAt: Long
)
