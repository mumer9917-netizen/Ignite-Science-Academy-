package com.ignitescience.academy.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademyDao {
    @Query(
        """
        SELECT * FROM students
        WHERE (:classFilter = 'ALL' OR className = :classFilter)
          AND (
            name LIKE '%' || :query || '%'
            OR fatherName LIKE '%' || :query || '%'
            OR rollNumber LIKE '%' || :query || '%'
            OR className LIKE '%' || :query || '%'
          )
        ORDER BY name ASC
        """
    )
    fun searchStudents(query: String, classFilter: String): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students ORDER BY name ASC")
    fun observeAllStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE id = :studentId")
    fun observeStudent(studentId: Long): Flow<StudentEntity?>

    @Query("SELECT * FROM students WHERE id = :studentId")
    suspend fun getStudentById(studentId: Long): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    @Query("SELECT * FROM attendance WHERE date = :date")
    fun observeAttendanceByDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE studentId = :studentId ORDER BY date DESC")
    fun observeStudentAttendance(studentId: Long): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(record: AttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendanceBatch(records: List<AttendanceEntity>)

    @Query("SELECT * FROM fee_records WHERE monthKey = :monthKey")
    fun observeFeesByMonth(monthKey: String): Flow<List<FeeRecordEntity>>

    @Query("SELECT * FROM fee_records WHERE studentId = :studentId ORDER BY monthKey DESC")
    fun observeStudentFees(studentId: Long): Flow<List<FeeRecordEntity>>

    @Query("SELECT * FROM fee_records WHERE monthKey = :monthKey AND status = 'PAID'")
    suspend fun getPaidFeesForMonth(monthKey: String): List<FeeRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFeeRecord(record: FeeRecordEntity)

    @Query("SELECT * FROM exams ORDER BY date DESC, id DESC")
    fun observeExams(): Flow<List<ExamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamEntity): Long

    @Update
    suspend fun updateExam(exam: ExamEntity)

    @Delete
    suspend fun deleteExam(exam: ExamEntity)

    @Query("SELECT * FROM exam_marks WHERE examId = :examId")
    fun observeMarksForExam(examId: Long): Flow<List<ExamMarkEntity>>

    @Query("SELECT * FROM exam_marks WHERE studentId = :studentId")
    fun observeMarksForStudent(studentId: Long): Flow<List<ExamMarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamMark(mark: ExamMarkEntity)
}
