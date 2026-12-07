package com.example.storagelab

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.widget.doAfterTextChanged
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityCampusNotesBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class CampusNotesActivity : AppCompatActivity() {
    private lateinit var b: ActivityCampusNotesBinding
    private val dao by lazy { NotesDb.get(this).noteDao() }
    private val searchFlow = MutableStateFlow("")
    private var pendingAttachmentPath: String? = null
    private var latestNotes: List<Note> = emptyList()

    private val pickAttachment = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            pendingAttachmentPath = withContext(Dispatchers.IO) { copyToPrivate(uri) }
            b.ivPreview.setImageURI(Uri.fromFile(File(pendingAttachmentPath!!)))
        }
    }

    private val exportNote = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val note = latestNotes.firstOrNull() ?: return@registerForActivityResult
        uri ?: return@registerForActivityResult
        lifecycleScope.launch(Dispatchers.IO) {
            contentResolver.openOutputStream(uri)?.use { out ->
                out.write("${note.title}\n\n${note.body}\n".toByteArray())
            }
        }
    }

    private fun copyToPrivate(uri: Uri): String {
        val dir = File(filesDir, "attachments").apply { mkdirs() }
        val out = File(dir, "img_${System.currentTimeMillis()}.jpg")
        contentResolver.openInputStream(uri)?.use { input ->
            out.outputStream().use { output -> input.copyTo(output) }
        }
        return out.absolutePath
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityCampusNotesBinding.inflate(layoutInflater)
        setContentView(b.root)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.data.collect { prefs ->
                    val name = prefs[Keys.NAME] ?: "Student"
                    val dark = prefs[Keys.DARK] ?: false
                    b.tvGreeting.text = "Welcome, $name"
                    if (b.swDark.isChecked != dark) b.swDark.isChecked = dark
                    AppCompatDelegate.setDefaultNightMode(
                        if (dark) AppCompatDelegate.MODE_NIGHT_YES
                        else AppCompatDelegate.MODE_NIGHT_NO
                    )
                }
            }
        }

        b.swDark.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch { dataStore.edit { it[Keys.DARK] = isChecked } }
        }

        b.etSearch.doAfterTextChanged { searchFlow.value = it?.toString().orEmpty() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                searchFlow.flatMapLatest { q ->
                    if (q.isBlank()) dao.allNotes() else dao.searchByTitle(q)
                }.collect { notes ->
                    latestNotes = notes
                    b.tvOutput.text = notes.joinToString("\n\n") {
                        "#${it.id} ${it.title}\n${it.body}\nAttachment: ${it.attachmentPath ?: "None"}"
                    }
                }
            }
        }

        b.btnAttach.setOnClickListener {
            pickAttachment.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        b.btnAddNote.setOnClickListener {
            val title = b.etTitle.text.toString().trim()
            val body = b.etBody.text.toString().trim()
            if (title.isBlank()) return@setOnClickListener
            lifecycleScope.launch {
                dao.insert(Note(title = title, body = body, attachmentPath = pendingAttachmentPath))
                pendingAttachmentPath = null
                b.ivPreview.setImageDrawable(null)
                b.etTitle.text.clear()
                b.etBody.text.clear()
            }
        }

        b.btnDeleteFirst.setOnClickListener {
            val target = latestNotes.firstOrNull() ?: return@setOnClickListener
            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    target.attachmentPath?.let { File(it).delete() }
                }
                dao.delete(target)
            }
        }

        b.btnExport.setOnClickListener {
            val title = latestNotes.firstOrNull()?.title ?: "note"
            exportNote.launch("$title.txt")
        }
    }
}