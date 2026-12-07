package com.example.storagelab

import android.Manifest
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask3Binding

class Task3Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask3Binding
    private var lastSummary = "Receipt #001\nTotal: RM25.00\n"

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            b.ivPreview.setImageURI(uri)
            show("Picked: $uri")
        } else {
            show("No image picked")
        }
    }

    private val pickAndCopy = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            copyPickedImageToGallery(uri)
        }
    }

    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            contentResolver.openOutputStream(it)?.use { os ->
                os.write(lastSummary.toByteArray())
            }
            show("Saved: $it")
        }
    }

    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val text = contentResolver.openInputStream(it)
                ?.bufferedReader()?.use { r -> r.readText() }
            show(text ?: "Could not be read")
        }
    }

    private val askPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        show("READ_MEDIA_IMAGES granted = $granted")
        listImages()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnPick.setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        b.btnSaveDoc.setOnClickListener {
            lastSummary = "Receipt #001\nTotal: RM25.00\n"
            createDoc.launch("receipt.txt")
        }

        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("text/plain"))
        }

        b.btnSaveMedia.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) saveBitmapToPictures()
            else show("Requires Android 10 or higher")
        }

        b.btnQueryMedia.setOnClickListener { listImages() }

        b.btnPermission.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                askPerm.launch(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                show("Requires API 33+")
            }
        }

        b.btnCopyGallery.setOnClickListener {
            pickAndCopy.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {
        val bmp = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
        Canvas(bmp).drawColor(Color.CYAN)

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "task3_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/StorageLab")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri == null) {
            show("Failed to create MediaStore entry")
            return
        }

        contentResolver.openOutputStream(uri)?.use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        contentResolver.update(uri, values, null, null)
        show("Saved: $uri")
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun copyPickedImageToGallery(sourceUri: Uri) {
        val customName = b.etCopyName.text.toString().trim().ifBlank { "copy_${System.currentTimeMillis()}" }
        val fileName = "$customName.jpg"

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/StorageLab")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val destUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return
        var bytesCopied = 0L

        contentResolver.openInputStream(sourceUri)?.use { input ->
            contentResolver.openOutputStream(destUri)?.use { output ->
                bytesCopied = input.copyTo(output)
            }
        }

        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        contentResolver.update(destUri, values, null, null)

        show("Copied $fileName ($bytesCopied bytes)")
        lastSummary = "File: $fileName\nSize: $bytesCopied bytes\n"
        createDoc.launch("${customName}_summary.txt")
    }

    private fun listImages() {
        val proj = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME)
        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            proj, null, null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { c ->
            show("Visible images: ${c.count}")
            val nameIdx = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            var n = 0
            while (c.moveToNext() && n < 5) {
                show(" - ${c.getString(nameIdx)}")
                n++
            }
        }
    }
}