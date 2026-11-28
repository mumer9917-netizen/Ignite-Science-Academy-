package com.ignitescience.academy

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ignitescience.academy.data.local.AcademyDatabase
import com.ignitescience.academy.data.local.AttendanceEntity
import com.ignitescience.academy.data.local.FeeRecordEntity
import com.ignitescience.academy.data.preferences.AcademyPreferences
import com.ignitescience.academy.data.preferences.SettingsDataStore
import com.ignitescience.academy.notifications.AcademyNotificationHelper
import com.ignitescience.academy.ui.screens.*
import com.ignitescience.academy.ui.theme.IgniteAcademyTheme
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val settingsStore = remember { SettingsDataStore(context) }
            val prefs by settingsStore.preferences.collectAsState(initial = AcademyPreferences())
            val db = remember { AcademyDatabase.getInstance(context) }
            val dao = remember { db.academyDao() }
            val scope = rememberCoroutineScope()

            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) {}

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            val layoutDir = if (prefs.languageCode == "ur") LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                IgniteAcademyTheme(darkTheme = prefs.darkMode) {
                    val navController = rememberNavController()
                    val backStack by navController.currentBackStackEntryAsState()
                    val currentRoute = backStack?.destination?.route ?: "home"

                    var searchQuery by remember { mutableStateOf("") }
                    var selectedClass by remember { mutableStateOf("ALL") }
                    var attendanceDate by remember { mutableStateOf(LocalDate.now().toString()) }
                    var feeMonth by remember { mutableStateOf(YearMonth.now().toString()) }
                    var selectedExamId by remember { mutableStateOf<Long?>(null) }

                    val allStudents by dao.observeAllStudents().collectAsState(initial = emptyList())
                    val filteredStudents by dao.searchStudents(searchQuery, selectedClass).collectAsState(initial = emptyList())
                    val todayAttendance by dao.observeAttendanceByDate(LocalDate.now().toString()).collectAsState(initial = emptyList())
                    val selectedDateAttendance by dao.observeAttendanceByDate(attendanceDate).collectAsState(initial = emptyList())
                    val currentMonthFees by dao.observeFeesByMonth(YearMonth.now().toString()).collectAsState(initial = emptyList())
                    val selectedMonthFees by dao.observeFeesByMonth(feeMonth).collectAsState(initial = emptyList())
                    val exams by dao.observeExams().collectAsState(initial = emptyList())

                    val activeExamId = selectedExamId ?: exams.firstOrNull()?.id
                    val marksForExam by (
                        if (activeExamId != null) dao.observeMarksForExam(activeExamId)
                        else kotlinx.coroutines.flow.flowOf(emptyList())
                    ).collectAsState(initial = emptyList())

                    val classes = listOf(
                        "9th Science",
                        "10th Science",
                        "1st Year Pre-Med",
                        "1st Year Pre-Eng",
                        "2nd Year Pre-Med",
                        "2nd Year Pre-Eng"
                    )

                    val showBottomBar = currentRoute in setOf("home", "students", "attendance", "fees", "exams")

                    Scaffold(
                        bottomBar = {
                            if (showBottomBar) {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = currentRoute == "home",
                                        onClick = { navController.navigate("home") { launchSingleTop = true } },
                                        icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                                        label = { Text(stringResource(R.string.nav_home)) }
                                    )
                                    NavigationBarItem(
                                        selected = currentRoute == "students",
                                        onClick = { navController.navigate("students") { launchSingleTop = true } },
                                        icon = { Icon(Icons.Rounded.People, contentDescription = null) },
                                        label = { Text(stringResource(R.string.nav_students)) }
                                    )
                                    NavigationBarItem(
                                        selected = currentRoute == "attendance",
                                        onClick = { navController.navigate("attendance") { launchSingleTop = true } },
                                        icon = { Icon(Icons.Rounded.FactCheck, contentDescription = null) },
                                        label = { Text(stringResource(R.string.nav_attendance)) }
                                    )
                                    NavigationBarItem(
                                        selected = currentRoute == "fees",
                                        onClick = { navController.navigate("fees") { launchSingleTop = true } },
                                        icon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                                        label = { Text(stringResource(R.string.nav_fees)) }
                                    )
                                    NavigationBarItem(
                                        selected = currentRoute == "exams",
                                        onClick = { navController.navigate("exams") { launchSingleTop = true } },
                                        icon = { Icon(Icons.Rounded.School, contentDescription = null) },
                                        label = { Text(stringResource(R.string.nav_exams)) }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "home",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("home") {
                                val paidIds = currentMonthFees.filter { it.status == "PAID" }.map { it.studentId }.toSet()
                                HomeScreen(
                                    totalStudents = allStudents.size,
                                    presentToday = todayAttendance.count { it.status == "PRESENT" || it.status == "LATE" },
                                    collectedFees = currentMonthFees.sumOf { it.amountPaid },
                                    pendingFeesCount = allStudents.count { it.id !in paidIds },
                                    totalExams = exams.size,
                                    onQuickSearch = { query ->
                                        searchQuery = query
                                        navController.navigate("students")
                                    },
                                    onNavigateStudents = { navController.navigate("students") },
                                    onNavigateRegister = { navController.navigate("student_form/-1") },
                                    onNavigateAttendance = { navController.navigate("attendance") },
                                    onNavigateFees = { navController.navigate("fees") },
                                    onNavigateExams = { navController.navigate("exams") },
                                    onNavigateSettings = { navController.navigate("settings") }
                                )
                            }

                            composable("students") {
                                StudentsDirectoryScreen(
                                    students = filteredStudents,
                                    searchQuery = searchQuery,
                                    selectedClass = selectedClass,
                                    classes = classes,
                                    onSearchChange = { searchQuery = it },
                                    onClassChange = { selectedClass = it },
                                    onStudentClick = { stu -> navController.navigate("student_profile/${stu.id}") },
                                    onEditClick = { stu -> navController.navigate("student_form/${stu.id}") },
                                    onAddClick = { navController.navigate("student_form/-1") }
                                )
                            }

                            composable(
                                route = "student_form/{studentId}",
                                arguments = listOf(navArgument("studentId") { type = NavType.LongType })
                            ) { entry ->
                                val editId = entry.arguments?.getLong("studentId") ?: -1L
                                val existing by (
                                    if (editId > 0) dao.observeStudent(editId)
                                    else kotlinx.coroutines.flow.flowOf(null)
                                ).collectAsState(initial = null)

                                StudentFormScreen(
                                    existingStudent = existing,
                                    defaultMonthlyFee = prefs.defaultMonthlyFee,
                                    classes = classes,
                                    onSave = { entity ->
                                        scope.launch {
                                            if (entity.id > 0) dao.updateStudent(entity)
                                            else dao.insertStudent(entity)
                                            navController.popBackStack()
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = "student_profile/{studentId}",
                                arguments = listOf(navArgument("studentId") { type = NavType.LongType })
                            ) { entry ->
                                val studentId = entry.arguments?.getLong("studentId") ?: -1L
                                val student by dao.observeStudent(studentId).collectAsState(initial = null)
                                val stuAttendance by dao.observeStudentAttendance(studentId).collectAsState(initial = emptyList())
                                val stuFees by dao.observeStudentFees(studentId).collectAsState(initial = emptyList())
                                val stuMarks by dao.observeMarksForStudent(studentId).collectAsState(initial = emptyList())

                                student?.let { currentStudent ->
                                    StudentProfileScreen(
                                        student = currentStudent,
                                        attendanceHistory = stuAttendance,
                                        feeHistory = stuFees,
                                        exams = exams,
                                        examMarks = stuMarks,
                                        onBack = { navController.popBackStack() },
                                        onEdit = { navController.navigate("student_form/${currentStudent.id}") },
                                        onDelete = {
                                            scope.launch {
                                                dao.deleteStudent(currentStudent)
                                                navController.popBackStack()
                                            }
                                        },
                                        onToggleCurrentMonthFeePaid = { markPaid ->
                                            val month = YearMonth.now().toString()
                                            val existingFee = stuFees.find { it.monthKey == month }
                                            scope.launch {
                                                dao.upsertFeeRecord(
                                                    FeeRecordEntity(
                                                        id = existingFee?.id ?: 0,
                                                        studentId = currentStudent.id,
                                                        monthKey = month,
                                                        amountDue = currentStudent.monthlyFee,
                                                        amountPaid = if (markPaid) currentStudent.monthlyFee else 0,
                                                        status = if (markPaid) "PAID" else "UNPAID",
                                                        paidDate = if (markPaid) LocalDate.now().toString() else null
                                                    )
                                                )
                                            }
                                        }
                                    )
                                }
                            }

                            composable("attendance") {
                                AttendanceScreen(
                                    students = allStudents,
                                    attendanceList = selectedDateAttendance,
                                    selectedDate = attendanceDate,
                                    classes = classes,
                                    onDateChange = { attendanceDate = it },
                                    onMarkAttendance = { studentId, status ->
                                        scope.launch {
                                            val existing = selectedDateAttendance.find { it.studentId == studentId }
                                            dao.upsertAttendance(
                                                AttendanceEntity(
                                                    id = existing?.id ?: 0,
                                                    studentId = studentId,
                                                    date = attendanceDate,
                                                    status = status
                                                )
                                            )
                                        }
                                    },
                                    onMarkAllPresent = { ids ->
                                        scope.launch {
                                            val existingMap = selectedDateAttendance.associateBy { it.studentId }
                                            dao.upsertAttendanceBatch(
                                                ids.map { id ->
                                                    AttendanceEntity(
                                                        id = existingMap[id]?.id ?: 0,
                                                        studentId = id,
                                                        date = attendanceDate,
                                                        status = "PRESENT"
                                                    )
                                                }
                                            )
                                        }
                                    }
                                )
                            }

                            composable("fees") {
                                FeesScreen(
                                    students = allStudents,
                                    feeRecords = selectedMonthFees,
                                    selectedMonth = feeMonth,
                                    onMonthChange = { feeMonth = it },
                                    onSaveFeeRecord = { record ->
                                        scope.launch { dao.upsertFeeRecord(record) }
                                    },
                                    onSendFeeReminders = { unpaidCount ->
                                        AcademyNotificationHelper.showNotification(
                                            context = context,
                                            channelId = AcademyNotificationHelper.CHANNEL_FEE,
                                            notificationId = 2001,
                                            title = context.getString(R.string.fee_reminder_title),
                                            body = "$unpaidCount student(s) have unpaid fees for $feeMonth."
                                        )
                                    }
                                )
                            }

                            composable("exams") {
                                ExamsScreen(
                                    students = allStudents,
                                    exams = exams,
                                    classes = classes,
                                    selectedExamId = activeExamId,
                                    marksForSelectedExam = marksForExam,
                                    onSelectExam = { selectedExamId = it },
                                    onCreateExam = { exam ->
                                        scope.launch {
                                            val id = dao.insertExam(exam)
                                            selectedExamId = id
                                        }
                                    },
                                    onDeleteExam = { exam ->
                                        scope.launch { dao.deleteExam(exam) }
                                    },
                                    onPublishExam = { exam ->
                                        scope.launch {
                                            dao.updateExam(exam.copy(published = true))
                                            AcademyNotificationHelper.showNotification(
                                                context = context,
                                                channelId = AcademyNotificationHelper.CHANNEL_EXAM,
                                                notificationId = 3001,
                                                title = context.getString(R.string.exam_update_title),
                                                body = "${exam.title} (${exam.className}) results published."
                                            )
                                        }
                                    },
                                    onSaveMark = { mark ->
                                        scope.launch { dao.upsertExamMark(mark) }
                                    }
                                )
                            }

                            composable("settings") {
                                SettingsScreen(
                                    prefs = prefs,
                                    onBack = { navController.popBackStack() },
                                    onToggleLanguage = {
                                        scope.launch {
                                            settingsStore.setLanguage(if (prefs.languageCode == "en") "ur" else "en")
                                        }
                                    },
                                    onToggleDarkMode = { enabled ->
                                        scope.launch { settingsStore.setDarkMode(enabled) }
                                    },
                                    onTestFeeNotification = {
                                        AcademyNotificationHelper.showNotification(
                                            context = context,
                                            channelId = AcademyNotificationHelper.CHANNEL_FEE,
                                            notificationId = 2002,
                                            title = context.getString(R.string.fee_reminder_title),
                                            body = "Monthly academy fee reminder for Ignite Science Academy."
                                        )
                                    },
                                    onTestExamNotification = {
                                        AcademyNotificationHelper.showNotification(
                                            context = context,
                                            channelId = AcademyNotificationHelper.CHANNEL_EXAM,
                                            notificationId = 3002,
                                            title = context.getString(R.string.exam_update_title),
                                            body = "New examination marksheet and results are ready."
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
