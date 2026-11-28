package com.ignitescience.academy.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.R
import com.ignitescience.academy.data.local.AttendanceEntity
import com.ignitescience.academy.data.local.ExamEntity
import com.ignitescience.academy.data.local.ExamMarkEntity
import com.ignitescience.academy.data.local.FeeRecordEntity
import com.ignitescience.academy.data.local.StudentEntity
import com.ignitescience.academy.data.preferences.AcademyPreferences
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun AttendanceScreen(
    students: List<StudentEntity>,
    attendanceList: List<AttendanceEntity>,
    selectedDate: String,
    classes: List<String>,
    onDateChange: (String) -> Unit,
    onMarkAttendance: (Long, String) -> Unit,
    onMarkAllPresent: (List<Long>) -> Unit
) {
    var selectedClass by remember { mutableStateOf("ALL") }
    val filtered = remember(students, selectedClass) {
        students.filter { selectedClass == "ALL" || it.className == selectedClass }
    }
    val statusMap = remember(attendanceList) {
        attendanceList.associate { it.studentId to it.status }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        onDateChange(LocalDate.parse(selectedDate).minusDays(1).toString())
                    }
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day")
                }
                Text(
                    text = selectedDate,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = {
                        onDateChange(LocalDate.parse(selectedDate).plusDays(1).toString())
                    }
                ) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next day")
                }
            }

            if (filtered.isNotEmpty()) {
                Button(onClick = { onMarkAllPresent(filtered.map { it.id }) }) {
                    Text(stringResource(R.string.mark_all_present))
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedClass == "ALL",
                    onClick = { selectedClass = "ALL" },
                    label = { Text("All") }
                )
            }
            items(classes) { cls ->
                FilterChip(
                    selected = selectedClass == cls,
                    onClick = { selectedClass = cls },
                    label = { Text(cls) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filtered, key = { it.id }) { student ->
                val status = statusMap[student.id]
                ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StudentPhotoAvatar(student.name, student.photoUri, 44)
                            Column {
                                Text(student.name, fontWeight = FontWeight.SemiBold)
                                Text("${student.rollNumber} · ${student.className}", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "PRESENT" to stringResource(R.string.present),
                                "LATE" to stringResource(R.string.late),
                                "ABSENT" to stringResource(R.string.absent)
                            ).forEach { (code, label) ->
                                val selected = status == code
                                if (selected) {
                                    Button(
                                        onClick = { onMarkAttendance(student.id, code) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(label)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onMarkAttendance(student.id, code) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(label)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeesScreen(
    students: List<StudentEntity>,
    feeRecords: List<FeeRecordEntity>,
    selectedMonth: String,
    onMonthChange: (String) -> Unit,
    onSaveFeeRecord: (FeeRecordEntity) -> Unit,
    onSendFeeReminders: (Int) -> Unit
) {
    val feeMap = remember(feeRecords) { feeRecords.associateBy { it.studentId } }
    val expected = students.sumOf { feeMap[it.id]?.amountDue ?: it.monthlyFee }
    val collected = students.sumOf { feeMap[it.id]?.amountPaid ?: 0 }
    val unpaidCount = students.count { (feeMap[it.id]?.amountPaid ?: 0) < (feeMap[it.id]?.amountDue ?: it.monthlyFee) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        onMonthChange(YearMonth.parse(selectedMonth).minusMonths(1).toString())
                    }
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month")
                }
                Text(selectedMonth, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = {
                        onMonthChange(YearMonth.parse(selectedMonth).plusMonths(1).toString())
                    }
                ) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next month")
                }
            }

            OutlinedButton(onClick = { onSendFeeReminders(unpaidCount) }) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Remind ($unpaidCount)")
            }
        }

        ElevatedCard(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Expected", style = MaterialTheme.typography.labelSmall)
                    Text("Rs $expected", fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Collected", style = MaterialTheme.typography.labelSmall)
                    Text("Rs $collected", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Column {
                    Text("Pending", style = MaterialTheme.typography.labelSmall)
                    Text("Rs ${(expected - collected).coerceAtLeast(0)}", fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(students, key = { it.id }) { student ->
                val rec = feeMap[student.id]
                val due = rec?.amountDue ?: student.monthlyFee
                val paid = rec?.amountPaid ?: 0
                val isPaid = rec?.status == "PAID"

                ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.name, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${student.rollNumber} · Rs $paid / $due",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = {
                                onSaveFeeRecord(
                                    FeeRecordEntity(
                                        id = rec?.id ?: 0,
                                        studentId = student.id,
                                        monthKey = selectedMonth,
                                        amountDue = due,
                                        amountPaid = if (isPaid) 0 else due,
                                        status = if (isPaid) "UNPAID" else "PAID",
                                        paidDate = if (isPaid) null else LocalDate.now().toString()
                                    )
                                )
                            }
                        ) {
                            Text(if (isPaid) stringResource(R.string.paid) else stringResource(R.string.unpaid))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExamsScreen(
    students: List<StudentEntity>,
    exams: List<ExamEntity>,
    classes: List<String>,
    selectedExamId: Long?,
    marksForSelectedExam: List<ExamMarkEntity>,
    onSelectExam: (Long) -> Unit,
    onCreateExam: (ExamEntity) -> Unit,
    onDeleteExam: (ExamEntity) -> Unit,
    onPublishExam: (ExamEntity) -> Unit,
    onSaveMark: (ExamMarkEntity) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    val activeExam = exams.find { it.id == selectedExamId } ?: exams.firstOrNull()
    val marksMap = remember(marksForSelectedExam) { marksForSelectedExam.associateBy { it.studentId } }
    val classStudents = remember(students, activeExam) {
        if (activeExam == null) emptyList() else students.filter { it.className == activeExam.className }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.nav_exams), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Button(onClick = { showCreateDialog = true }) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("New Exam")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(exams, key = { it.id }) { exam ->
                FilterChip(
                    selected = exam.id == activeExam?.id,
                    onClick = { onSelectExam(exam.id) },
                    label = { Text("${exam.title} (${exam.className})") }
                )
            }
        }

        if (activeExam != null) {
            Spacer(modifier = Modifier.height(10.dp))
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeExam.title, fontWeight = FontWeight.Bold)
                        Text("${activeExam.subject} · Total ${activeExam.totalMarks} · Pass ${activeExam.passingMarks}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row {
                        Button(onClick = { onPublishExam(activeExam) }) {
                            Text(if (activeExam.published) "Published" else "Publish")
                        }
                        IconButton(onClick = { onDeleteExam(activeExam) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete exam")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(classStudents, key = { it.id }) { student ->
                    val existing = marksMap[student.id]
                    var marksText by remember(existing?.obtainedMarks, activeExam.id) {
                        mutableStateOf(existing?.obtainedMarks?.toString() ?: "")
                    }
                    val obtained = marksText.toIntOrNull() ?: 0
                    val pct = if (activeExam.totalMarks > 0) (obtained * 100) / activeExam.totalMarks else 0

                    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(student.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (marksText.isBlank()) "Enter marks" else "$pct% · ${if (obtained >= activeExam.passingMarks) "Pass" else "Fail"}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            OutlinedTextField(
                                value = marksText,
                                onValueChange = { raw ->
                                    marksText = raw
                                    val parsed = raw.toIntOrNull()
                                    if (parsed != null) {
                                        onSaveMark(
                                            ExamMarkEntity(
                                                id = existing?.id ?: 0,
                                                examId = activeExam.id,
                                                studentId = student.id,
                                                obtainedMarks = parsed.coerceIn(0, activeExam.totalMarks)
                                            )
                                        )
                                    }
                                },
                                label = { Text("/ ${activeExam.totalMarks}") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(104.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var cls by remember { mutableStateOf(classes.first()) }
        var subject by remember { mutableStateOf("Physics") }
        var total by remember { mutableStateOf("50") }
        var passing by remember { mutableStateOf("20") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Examination") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Exam Title") })
                    OutlinedTextField(value = cls, onValueChange = { cls = it }, label = { Text("Class") })
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") })
                    OutlinedTextField(value = total, onValueChange = { total = it }, label = { Text("Total Marks") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = passing, onValueChange = { passing = it }, label = { Text("Passing Marks") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreateExam(
                                ExamEntity(
                                    title = title.trim(),
                                    date = LocalDate.now().toString(),
                                    className = cls.trim(),
                                    subject = subject.trim(),
                                    totalMarks = total.toIntOrNull() ?: 50,
                                    passingMarks = passing.toIntOrNull() ?: 20
                                )
                            )
                            showCreateDialog = false
                        }
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SettingsScreen(
    prefs: AcademyPreferences,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onTestFeeNotification: () -> Unit,
    onTestExamNotification: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(stringResource(R.string.nav_settings), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.language_setting))
                    Button(onClick = onToggleLanguage) {
                        Text(if (prefs.languageCode == "ur") "English" else "اردو")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Mode")
                    Switch(checked = prefs.darkMode, onCheckedChange = onToggleDarkMode)
                }
            }
        }

        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Push Notifications", fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = onTestFeeNotification, modifier = Modifier.fillMaxWidth()) {
                    Text("Send Test Fee Reminder Notification")
                }
                OutlinedButton(onClick = onTestExamNotification, modifier = Modifier.fillMaxWidth()) {
                    Text("Send Test Exam Update Notification")
                }
            }
        }
    }
}
