package com.example.storagelab

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityTask10Binding
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class Task10Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask10Binding
    private val dao by lazy { AppDb.get(this).students() }
    private val searchQuery = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask10Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.etSearch.doAfterTextChanged { text ->
            searchQuery.value = text?.toString().orEmpty()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                searchQuery.flatMapLatest { q ->
                    if (q.isBlank()) dao.all() else dao.search(q)
                }.collect { list ->
                    b.tvOutput.text = list.joinToString("\n") {
                        "${it.id} | ${it.name} | ${it.email}"
                    }
                }
            }
        }

        b.btnInsert.setOnClickListener {
            lifecycleScope.launch {
                dao.insert(
                    Student(
                        name = b.etName.text.toString(),
                        email = b.etEmail.text.toString()
                    )
                )
            }
        }

        b.btnUpdate.setOnClickListener {
            val id = b.etId.text.toString().toIntOrNull() ?: return@setOnClickListener
            lifecycleScope.launch {
                dao.update(
                    Student(id, b.etName.text.toString(), b.etEmail.text.toString())
                )
            }
        }

        b.btnDelete.setOnClickListener {
            val id = b.etId.text.toString().toIntOrNull() ?: return@setOnClickListener
            lifecycleScope.launch {
                dao.delete(Student(id, "", ""))
            }
        }

        b.btnCountMain.setOnClickListener {
            lifecycleScope.launch {
                val count = dao.countNow()
                Toast.makeText(this@Task10Activity, "Total: $count", Toast.LENGTH_SHORT).show()
            }
        }
    }
}