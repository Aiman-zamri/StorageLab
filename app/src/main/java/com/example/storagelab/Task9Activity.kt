package com.example.storagelab

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask9Binding
import java.util.Scanner

class Task9Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask9Binding
    private lateinit var db: SQLiteDatabase

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun openDb(): SQLiteDatabase {
        if (!::db.isInitialized || !db.isOpen) {
            db = openOrCreateDatabase("import_demo", MODE_PRIVATE, null)
        }
        return db
    }

    private fun importSql(database: SQLiteDatabase, resId: Int): Int {
        var count = 0
        val query = StringBuilder()
        Scanner(resources.openRawResource(resId)).use { scan ->
            while (scan.hasNextLine()) {
                val line = scan.nextLine().trim()
                if (line.isBlank() || line.startsWith("--")) continue
                query.append(line).append("\n")
                if (line.endsWith(";")) {
                    database.execSQL(query.toString())
                    count++
                    query.clear()
                }
            }
        }
        return count
    }

    private fun runImportWithTransaction() {
        val d = openDb()
        d.beginTransaction()
        try {
            val n = importSql(d, R.raw.school_seed)
            d.setTransactionSuccessful()
            show("$n statements executed")
        } catch (e: SQLException) {
            show("Import cancelled: ${e.message}")
        } finally {
            d.endTransaction()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask9Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnImport.setOnClickListener { runImportWithTransaction() }

        b.btnList.setOnClickListener {
            val d = openDb()
            d.rawQuery("SELECT COUNT(*) FROM lecturers", null).use { c ->
                if (c.moveToFirst()) show("Lecturers count: ${c.getInt(0)}")
            }
            d.rawQuery("SELECT code, title, credit FROM courses", null).use { c ->
                show("--- ${c.count} courses ---")
                while (c.moveToNext()) {
                    show("${c.getString(0)} | ${c.getString(1)} | ${c.getInt(2)}")
                }
            }
        }

        b.btnReset.setOnClickListener {
            if (::db.isInitialized && db.isOpen) db.close()
            deleteDatabase("import_demo")
            show("Database deleted. Re-importing...")
            runImportWithTransaction()
        }
    }

    override fun onDestroy() {
        if (::db.isInitialized && db.isOpen) db.close()
        super.onDestroy()
    }
}