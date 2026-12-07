package com.example.storagelab

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityTask5Binding
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

class Task5Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask5Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.data
                    .catch { e ->
                        if (e is IOException) emit(emptyPreferences()) else throw e
                    }
                    .collect { prefs ->
                        val name = prefs[Keys.NAME] ?: "(none yet)"
                        val dark = prefs[Keys.DARK] ?: false
                        val fontIdx = prefs[Keys.FONT_SIZE] ?: 1

                        b.tvLive.text = "Current name: $name"
                        b.tvLive.textSize = when (fontIdx) {
                            0 -> 14f
                            2 -> 22f
                            else -> 18f
                        }

                        if (b.swDark.isChecked != dark) b.swDark.isChecked = dark
                        AppCompatDelegate.setDefaultNightMode(
                            if (dark) AppCompatDelegate.MODE_NIGHT_YES
                            else AppCompatDelegate.MODE_NIGHT_NO
                        )
                    }
            }
        }

        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0
            lifecycleScope.launch {
                dataStore.edit { prefs ->
                    prefs[Keys.NAME] = name
                    prefs[Keys.AGE] = age
                }
                show("Saved: $name, $age")
            }
        }

        b.btnRead.setOnClickListener {
            lifecycleScope.launch {
                val prefs = dataStore.data.first()
                show("Read: ${prefs[Keys.NAME] ?: ""}, ${prefs[Keys.AGE] ?: 0}")
            }
        }

        b.swDark.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                dataStore.edit { it[Keys.DARK] = isChecked }
            }
        }

        b.btnFontSmall.setOnClickListener { setFontSize(0) }
        b.btnFontMedium.setOnClickListener { setFontSize(1) }
        b.btnFontLarge.setOnClickListener { setFontSize(2) }
    }

    private fun setFontSize(sizeCode: Int) {
        lifecycleScope.launch {
            dataStore.edit { it[Keys.FONT_SIZE] = sizeCode }
        }
    }
}