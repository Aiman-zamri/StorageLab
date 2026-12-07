package com.example.storagelab

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask7Binding

class Task7Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask7Binding
    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun listStudents() {
        b.tvOutput.text = ""
        db.rawQuery("SELECT id, name, email FROM students ORDER BY id", null).use { c ->
            show("--- ${c.count} rows ---")
            while (c.moveToNext()) {
                show("${c.getInt(0)} | ${c.getString(1)} | ${c.getString(2)}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask7Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnInsert.setOnClickListener {
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (name.isBlank() || !email.contains("@")) {
                show("Name must not be blank and email must contain @")
                return@setOnClickListener
            }

            val exists = db.rawQuery(
                "SELECT 1 FROM students WHERE email = ?", arrayOf(email)
            ).use { it.moveToFirst() }

            if (exists) {
                show("Email $email already exists")
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("name", name)
                put("email", email)
            }
            val rowId = db.insert("students", null, cv)
            show(if (rowId == -1L) "Insert failed" else "New row, id = $rowId")
            listStudents()
        }

        b.btnList.setOnClickListener { listStudents() }

        b.btnUpdate.setOnClickListener {
            val cv = ContentValues().apply { put("email", b.etEmail.text.toString().trim()) }
            val n = db.update("students", cv, "id = ?", arrayOf(b.etId.text.toString().trim()))
            show("$n rows updated")
            listStudents()
        }

        b.btnDelete.setOnClickListener {
            val id = b.etId.text.toString().trim()
            AlertDialog.Builder(this)
                .setTitle("Confirm Delete")
                .setMessage("Delete student with ID $id?")
                .setPositiveButton("Delete") { _, _ ->
                    val n = db.delete("students", "id = ?", arrayOf(id))
                    show("$n rows deleted")
                    listStudents()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        b.btnSearchUnsafe.setOnClickListener {
            val q = b.etName.text.toString()
            db.rawQuery("SELECT id, name FROM students WHERE name = '$q'", null).use { c ->
                show("[unsafe] ${c.count} results")
            }
        }

        b.btnSearchSafe.setOnClickListener {
            val q = b.etName.text.toString()
            db.rawQuery("SELECT id, name FROM students WHERE name = ?", arrayOf(q)).use { c ->
                show("[safe] ${c.count} results")
            }
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}