package com.example.storagelab

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask2Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Modify A: Append with timestamp (use MODE_PRIVATE to overwrite instead)
        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()
            openFileOutput("note.txt", MODE_APPEND).use {
                it.write("${System.currentTimeMillis()}: $text\n".toByteArray())
            }
            show("Appended to note.txt: $text")
        }

        // Modify B: Read line by line with line numbers
        b.btnRead.setOnClickListener {
            try {
                openFileInput("note.txt").bufferedReader().use { br ->
                    var n = 1
                    br.forEachLine { show("${n++}. $it") }
                }
            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // Investigate: File info
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")
            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // Cache storage
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt").writeText("temporary data")
            show("Written to cacheDir")
        }

        // External app-specific storage
        b.btnExternal.setOnClickListener {
            if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
                val dir = getExternalFilesDir(null)
                File(dir, "ext.txt").writeText("external app-specific data")
                show("Written to: ${dir?.absolutePath}")
            } else {
                show("External storage is not available")
            }
        }

        // Modify C: Read from res/raw
        b.btnRaw.setOnClickListener {
            Scanner(resources.openRawResource(R.raw.sample)).use { sc ->
                while (sc.hasNextLine()) show(sc.nextLine())
            }
        }

        // Make: Mini Note Manager (requires etFileName, btnSaveNamed, btnListFiles, btnDeleteFile)
        b.btnSaveNamed.setOnClickListener {
            val name = b.etFileName.text.toString().trim()
            val content = b.etInput.text.toString()
            if (name.isBlank()) {
                show("File name cannot be blank")
                return@setOnClickListener
            }
            openFileOutput(name, MODE_PRIVATE).use { it.write(content.toByteArray()) }
            show("Saved file: $name")
        }

        b.btnListFiles.setOnClickListener {
            val files = fileList()
            show("Files (${files.size}): ${files.joinToString(", ")}")
        }

        b.btnDeleteFile.setOnClickListener {
            val name = b.etFileName.text.toString().trim()
            if (name.isBlank()) {
                show("Enter a file name to delete")
                return@setOnClickListener
            }
            val deleted = deleteFile(name)
            show(if (deleted) "Deleted $name" else "Could not delete $name")
        }
    }
}