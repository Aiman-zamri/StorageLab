package com.example.storagelab

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.storagelab.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask4Binding
    private val prefs by lazy { getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        val openCount = prefs.getInt("open_count", 0) + 1
        prefs.edit { putInt("open_count", openCount) }
        show("Screen opened $openCount time(s)")

        val remembered = prefs.getString("remembered_user", "")
        if (!remembered.isNullOrEmpty()) {
            b.etName.setText(remembered)
            b.cbRemember.isChecked = true
        }

        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0
            prefs.edit {
                putString("name", name)
                putInt("age", age)
                putBoolean("dark", true)
                if (b.cbRemember.isChecked) putString("remembered_user", name)
                else remove("remembered_user")
            }
            show("Saved (apply): $name, $age")
        }

        b.btnCommit.setOnClickListener {
            val ok = prefs.edit()
                .putString("name", b.etName.text.toString())
                .commit()
            show("commit succeeded = $ok")
        }

        b.btnLoad.setOnClickListener {
            val name = prefs.getString("name", "")
            val age = prefs.getInt("age", 0)
            show("Loaded: name=$name, age=$age")
            prefs.all.forEach { (k, v) ->
                show("  $k = $v (${v?.javaClass?.simpleName})")
            }
        }

        b.btnClear.setOnClickListener {
            prefs.edit { clear() }
            show("Preferences cleared")
        }
    }
}