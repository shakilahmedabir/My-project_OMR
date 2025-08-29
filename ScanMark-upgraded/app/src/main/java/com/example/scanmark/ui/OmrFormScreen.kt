package com.example.scanmark.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.scanmark.omr.OmrLabelSet
import com.example.scanmark.omr.OmrPreferences

@Composable
fun OmrFormScreen(onPreview: (OmrPreferences) -> Unit) {
    var prefs by remember {
        mutableStateOf(
            OmrPreferences(
                questions = 50,
                optionsPerQuestion = 4,
                labelSet = OmrLabelSet.ENGLISH
            )
        )
    }
    val totalMarks = prefs.totalMarksComputed()
    val marksPerQ = prefs.effectiveMarksPerQ()

    Column(modifier = Modifier.padding(16.dp)) {
        Text("OMR Preferences", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = prefs.instituteName.orEmpty(),
            onValueChange = { prefs = prefs.copy(instituteName = it.ifBlank { null }) },
            label = { Text("Institute Name (optional)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = prefs.examName.orEmpty(),
            onValueChange = { prefs = prefs.copy(examName = it.ifBlank { null }) },
            label = { Text("Exam Name (optional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = prefs.className.orEmpty(),
                onValueChange = { prefs = prefs.copy(className = it.ifBlank { null }) },
                label = { Text("Class (optional)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = prefs.subjectName.orEmpty(),
                onValueChange = { prefs = prefs.copy(subjectName = it.ifBlank { null }) },
                label = { Text("Subject (optional)") },
                modifier = Modifier.weight(1f)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = prefs.timeText.orEmpty(),
                onValueChange = { prefs = prefs.copy(timeText = it.ifBlank { null }) },
                label = { Text("Time (optional)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = prefs.totalMarks?.toString() ?: "",
                onValueChange = { prefs = prefs.copy(totalMarks = it.toIntOrNull()) },
                label = { Text("Total Marks (optional)") },
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = prefs.examNote.orEmpty(),
            onValueChange = { prefs = prefs.copy(examNote = it.ifBlank { null }) },
            label = { Text("Exam note (optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = prefs.questions.toString(),
                onValueChange = { it.toIntOrNull()?.let { q -> if (q in 1..300) prefs = prefs.copy(questions = q) } },
                label = { Text("Number of Questions") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = prefs.optionsPerQuestion.toString(),
                onValueChange = { it.toIntOrNull()?.let { o -> if (o in 2..8) prefs = prefs.copy(optionsPerQuestion = o) } },
                label = { Text("Options per Question (2-8)") },
                modifier = Modifier.weight(1f)
            )
        }

        Text("OMR Labels:")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = prefs.labelSet == OmrLabelSet.ENGLISH, onClick = { prefs = prefs.copy(labelSet = OmrLabelSet.ENGLISH) }, label = { Text("English a/b/c/d") })
            FilterChip(selected = prefs.labelSet == OmrLabelSet.BANGLA, onClick = { prefs = prefs.copy(labelSet = OmrLabelSet.BANGLA) }, label = { Text("Bangla ক/খ/গ/ঘ") })
            FilterChip(selected = prefs.labelSet == OmrLabelSet.NUMERIC, onClick = { prefs = prefs.copy(labelSet = OmrLabelSet.NUMERIC) }, label = { Text("Numeric 1/2/3/4") })
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = prefs.maxColumns.toString(),
                onValueChange = { it.toIntOrNull()?.let { c -> if (c in 1..3) prefs = prefs.copy(maxColumns = c) } },
                label = { Text("Max columns (1-3)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = prefs.marksPerQuestion?.toString() ?: "",
                onValueChange = { prefs = prefs.copy(marksPerQuestion = it.toFloatOrNull()) },
                label = { Text("Marks per question (optional)") },
                modifier = Modifier.weight(1f)
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = prefs.negativePerWrong?.toString() ?: "",
                onValueChange = { prefs = prefs.copy(negativePerWrong = it.toFloatOrNull()) },
                label = { Text("Negative per wrong (optional)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = prefs.passLimit?.toString() ?: "",
                onValueChange = { prefs = prefs.copy(passLimit = it.toFloatOrNull()) },
                label = { Text("Pass limit (score or 0-1)") },
                modifier = Modifier.weight(1f)
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = prefs.invigilatorName?.toString() ?: "",
                onValueChange = { prefs = prefs.copy(invigilatorName = it.ifBlank { null }) },
                label = { Text("Invigilator name (optional)") },
                modifier = Modifier.weight(1f)
            )
            var showObt by remember { mutableStateOf(prefs.showObtainedMarksBox) }
            Switch(checked = showObt, onCheckedChange = { showObt = it; prefs = prefs.copy(showObtainedMarksBox = it) })
            Text("Obtained marks box")
        }
        OutlinedTextField(
            value = prefs.footerNote?.toString() ?: "",
            onValueChange = { prefs = prefs.copy(footerNote = it.ifBlank { null }) },
            label = { Text("Footer note (optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        Text("Computed: total = %.2f, per Q = %.2f".format(totalMarks, marksPerQ))

        Spacer(Modifier.height(12.dp))
        Button(onClick = { onPreview(prefs) }) {
            Text("Preview / Generate PDF")
        }
    }
}
