package com.example.storagelab

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String? = null
)

@Dao
interface StudentDao {
    @Insert suspend fun insert(s: Student)
    @Update suspend fun update(s: Student)
    @Delete suspend fun delete(s: Student)

    @Query("SELECT * FROM students")
    fun all(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE name LIKE '%' || :term || '%' ORDER BY name")
    fun search(term: String): Flow<List<Student>>

    @Query("SELECT COUNT(*) FROM students")
    suspend fun countNow(): Int
}

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey val code: String,
    val title: String,
    val credit: Int,
    val lecturer: String? = null
)

@Dao
interface CourseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(course: Course)

    @Delete
    suspend fun delete(course: Course)

    @Query("SELECT * FROM courses WHERE credit = :credit ORDER BY code")
    fun byCredit(credit: Int): Flow<List<Course>>

    @Query("SELECT * FROM courses ORDER BY code")
    fun all(): Flow<List<Course>>
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE students ADD COLUMN phone TEXT")
        db.execSQL("ALTER TABLE courses ADD COLUMN lecturer TEXT")
    }
}

@Database(entities = [Student::class, Course::class], version = 2, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun students(): StudentDao
    abstract fun courses(): CourseDao

    companion object {
        @Volatile private var INSTANCE: AppDb? = null

        fun get(ctx: Context): AppDb = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                ctx.applicationContext,
                AppDb::class.java,
                "room_school.db"
            ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
        }
    }
}