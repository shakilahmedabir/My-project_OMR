package com.example.scanmark.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Exam::class, Student::class, AnswerKey::class, ScanResult::class, OmrTemplate::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun examDao(): ExamDao
    abstract fun studentDao(): StudentDao
    abstract fun answerKeyDao(): AnswerKeyDao
    abstract fun scanResultDao(): ScanResultDao
    abstract fun templateDao(): TemplateDao
}

interface ExamDao
interface StudentDao
interface AnswerKeyDao
interface ScanResultDao
interface TemplateDao
