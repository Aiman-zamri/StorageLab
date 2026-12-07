package com.example.storagelab

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask6Binding

class Task6Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask6Binding
    private lateinit var db: SQLiteDatabase

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun ensureOpen(): SQLiteDatabase {
        if (!::db.isInitialized || !db.isOpen) {
            db = openOrCreateDatabase("school", MODE_PRIVATE, null)
        }
        return db
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)

        db = openOrCreateDatabase("school", MODE_PRIVATE, null)

        b.btnCreate.setOnClickListener {
            val d = ensureOpen()
            d.execSQL(
                "CREATE TABLE IF NOT EXISTS students (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT)"
            )
            d.execSQL(
                "CREATE TABLE IF NOT EXISTS courses (" +
                        "code TEXT PRIMARY KEY, title TEXT, credit INTEGER)"
            )
            show("Tables students & courses ready")
        }

        b.btnInsert.setOnClickListener {
            val d = ensureOpen()
            d.beginTransaction()
            try {
                d.execSQL("INSERT INTO students (name, email) VALUES ('Bart', 'bart@fox.com')")
                d.execSQL("INSERT INTO students (name, email) VALUES ('Milhouse', 'milhouse@fox.com')")
                d.execSQL("INSERT INTO students (name, email) VALUES ('Lisa', 'lisa@fox.com')")
                d.execSQL("INSERT INTO students (name, email) VALUES ('Ralph', 'ralph@fox.com')")

                d.execSQL("INSERT OR REPLACE INTO courses VALUES ('MOB101', 'Mobile Programming', 3)")
                d.execSQL("INSERT OR REPLACE INTO courses VALUES ('WEB101', 'Web Programming', 3)")
                d.execSQL("INSERT OR REPLACE INTO courses VALUES ('PRJ401', 'Final Year Project', 6)")

                d.setTransactionSuccessful()
                show("4 students & 3 courses inserted")
            } catch (e: SQLiteException) {
                show("Transaction rolled back: ${e.message}")
            } finally {
                d.endTransaction()
            }
        }

        b.btnCount.setOnClickListener {
            val d = ensureOpen()
            d.rawQuery("SELECT COUNT(*) FROM students", null).use { c ->
                if (c.moveToFirst()) show("Students count: ${c.getInt(0)}")
            }
            d.rawQuery("SELECT COUNT(*) FROM courses WHERE credit = ?", arrayOf("3")).use { c ->
                if (c.moveToFirst()) show("3-credit courses: ${c.getInt(0)}")
            }
        }

        b.btnBad.setOnClickListener {
            try {
                ensureOpen().execSQL("CREAT TABLE x (id INTEGER)")
            } catch (e: SQLiteException) {
                show("SQLiteException: ${e.message}")
            }
        }

        b.btnDrop.setOnClickListener {
            if (::db.isInitialized && db.isOpen) db.close()
            show("Database deleted = ${deleteDatabase("school")}")
        }
    }

    override fun onDestroy() {
        if (::db.isInitialized && db.isOpen) db.close()
        super.onDestroy()
    }
}