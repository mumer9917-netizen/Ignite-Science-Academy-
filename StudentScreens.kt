package com.ignitescience.academy.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ignitescience.academy.R
import com.ignitescience.academy.data.local.AttendanceEntity
import com.ignitescience.academy.data.local.ExamEntity
import com.ignitescience.academy.data.local.ExamMarkEntity
import com.ignitescience.academy.data.local.FeeRecordEntity
import com.ignitescience.academy.data.local.StudentEntity

@Composable
fun StudentsDirectoryScreen(
    students: List<StudentEntity>,
    searchQuery: String,
    selectedClass: String,
    classes: List<String>,
    onSearchChange: (String) -> Unit,
    onClassChange: (String) -> Unit,
    onStudentClick: (StudentEntity) -> Unit,
    onEditClick: (StudentEntity) -> Unit,
    onAddClick: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = stringResource(R.string.register_student))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedClass == "ALL",
                        onClick = { onClassChange("ALL") },
                        label = { Text("All") }
                    )
                }
                items(classes) { cls ->
                    FilterChip(
                        selected = selectedClass == cls,
                        onClick = { onClassChange(cls) },
                        label = { Text(cls) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (students.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No students found. Tap + to register.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(students, key = { it.id }) { student ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStudentClick(student) },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StudentPhotoAvatar(student.name, student.photoUri, 52)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${student.rollNumber} · ${student.className} · Rs ${student.monthlyFee}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onEditClick(student) }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.edit_student))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFormScreen(
    existingStudent: StudentEntity?,
    defaultMonthlyFee: Int,
    classes: List<String>,
    onSave: (StudentEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var name by remember(existingStudent) { mutableStateOf(existingStudent?.name ?: "") }
    var fatherName by remember(existingStudent) { mutableStateOf(existingStudent?.fatherName ?: "") }
    var rollNumber by remember(existingStudent) {
        mutableStateOf(existingStudent?.rollNumber ?: "ISA-${(100..999).random()}")
    }
    var selectedClass by remember(existingStudent) {
        mutableStateOf(existingStudent?.className ?: classes.first())
    }
    var classDropdownExpanded by remember { mutableStateOf(false) }
    var phone by remember(existingStudent) { mutableStateOf(existingStudent?.phone ?: "") }
    var monthlyFee by remember(existingStudent) {
        mutableStateOf((existingStudent?.monthlyFee ?: defaultMonthlyFee).toString())
    }
    var photoUri by remember(existingStudent) { mutableStateOf(existingStudent?.photoUri) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            photoUri = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = if (existingStudent == null) {
                    stringResource(R.string.register_student)
                } else {
                    stringResource(R.string.edit_student)
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StudentPhotoAvatar(name.ifBlank { "S" }, photoUri, 68)
            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                Icon(Icons.Rounded.PhotoCamera, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Select Photo")
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Student Name *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = fatherName,
            onValueChange = { fatherName = it },
            label = { Text("Father Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = classDropdownExpanded,
            onExpandedChange = { classDropdownExpanded = !classDropdownExpanded }
        ) {
            OutlinedTextField(
                value = selectedClass,
                onValueChange = {},
                readOnly = true,
                label = { Text("Class") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = classDropdownExpanded,
                onDismissRequest = { classDropdownExpanded = false }
            ) {
                classes.forEach { cls ->
                    DropdownMenuItem(
                        text = { Text(cls) },
                        onClick = {
                            selectedClass = cls
                            classDropdownExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = rollNumber,
            onValueChange = { rollNumber = it },
            label = { Text("Roll Number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Guardian Phone") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = monthlyFee,
            onValueChange = { monthlyFee = it },
            label = { Text("Monthly Fee") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        StudentEntity(
                            id = existingStudent?.id ?: 0,
                            rollNumber = rollNumber.trim(),
                            name = name.trim(),
                            fatherName = fatherName.trim(),
                            className = selectedClass,
                            phone = phone.trim(),
                            monthlyFee = monthlyFee.toIntOrNull() ?: defaultMonthlyFee,
                            admissionDate = existingStudent?.admissionDate
                                ?: java.time.LocalDate.now().toString(),
                            photoUri = photoUri
                        )
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (existingStudent == null) "Save Student Offline" else "Update Student Offline")
        }
    }
}

@Composable
fun StudentProfileScreen(
    student: StudentEntity,
    attendanceHistory: List<AttendanceEntity>,
    feeHistory: List<FeeRecordEntity>,
    exams: List<ExamEntity>,
    examMarks: List<ExamMarkEntity>,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleCurrentMonthFeePaid: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    val presentCount = attendanceHistory.count { it.status == "PRESENT" || it.status == "LATE" }
    val attendanceRate = if (attendanceHistory.isEmpty()) 0 else (presentCount * 100) / attendanceHistory.size
    val currentMonth = java.time.YearMonth.now().toString()
    val currentFee = feeHistory.find { it.monthKey == currentMonth }
    val isPaidThisMonth = currentFee?.status == "PAID"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.edit_student))
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.delete_student),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        item {
            ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        StudentPhotoAvatar(student.name, student.photoUri, 72)
                        Column {
                            Text(student.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Father: ${student.fatherName}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${student.rollNumber} · ${student.className}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (student.phone.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${student.phone}"))
                                    )
                                }
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Call")
                            }
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${student.phone}"))
                                    )
                                }
                            ) {
                                Icon(Icons.Rounded.Sms, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("SMS")
                            }
                        }
                    }
                }
            }
        }

        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Attendance Rate", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "$attendanceRate% ($presentCount/${attendanceHistory.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = { onToggleCurrentMonthFeePaid(!isPaidThisMonth) }
                    ) {
                        Text(if (isPaidThisMonth) "Fee Paid ($currentMonth)" else "Mark Fee Paid")
                    }
                }
            }
        }

        item {
            Text("Examination Results", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }

        if (examMarks.isEmpty()) {
            item {
                Text("No exam marks recorded yet.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(examMarks) { mark ->
                val exam = exams.find { it.id == mark.examId }
                if (exam != null) {
                    val pct = if (exam.totalMarks > 0) (mark.obtainedMarks * 100) / exam.totalMarks else 0
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(exam.title, fontWeight = FontWeight.SemiBold)
                                Text("${exam.subject} · ${exam.date}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                "${mark.obtainedMarks}/${exam.totalMarks} ($pct%)",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_student)) },
            text = { Text("Remove ${student.name} and all attendance, fee, and exam records?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun StudentPhotoAvatar(name: String, photoUri: String?, sizeDp: Int) {
    if (!photoUri.isNullOrBlank()) {
        AsyncImage(
            model = photoUri,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
        )
    } else {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(sizeDp.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
