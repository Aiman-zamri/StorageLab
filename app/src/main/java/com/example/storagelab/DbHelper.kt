package com.example.storagelab

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

data class StudentItem(val id: Int, val name: String, val email: String)

class DbHelper(ctx: Context) : SQLiteOpenHelper(ctx, "school.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        Log.d("LAB", "onCreate called")
        db.execSQL(
            "CREATE TABLE students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT, phone TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.d("LAB", "onUpgrade $oldVersion -> $newVersion")
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE students ADD COLUMN phone TEXT")
        }
    }

    fun search(term: String): List<StudentItem> {
        val list = mutableListOf<StudentItem>()
        readableDatabase.query(
            "students",
            arrayOf("id", "name", "email"),
            "name LIKE ?",
            arrayOf("%$term%"),
            null, null,
            "name ASC"
        ).use { c ->
            val iId = c.getColumnIndexOrThrow("id")
            val iName = c.getColumnIndexOrThrow("name")
            val iEmail = c.getColumnIndexOrThrow("email")
            while (c.moveToNext()) {
                list.add(StudentItem(c.getInt(iId), c.getString(iName), c.getString(iEmail)))
            }
        }
        return list
    }
}