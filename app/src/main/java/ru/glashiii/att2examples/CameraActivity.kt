package ru.glashiii.att2examples

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel

class CameraActivity : DemoActivity(R.layout.activity_camera) {
    private val preview by viewModels<CameraPreview>()

    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            preview.bitmap = bitmap
            findViewById<ImageView>(R.id.photo_preview).setImageBitmap(bitmap)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        findViewById<ImageView>(R.id.photo_preview).setImageBitmap(preview.bitmap)
        findViewById<Button>(R.id.take_photo).setOnClickListener {
            try {
                takePhoto.launch(null)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, R.string.no_camera, Toast.LENGTH_SHORT).show()
            }
        }
    }

    class CameraPreview : ViewModel() {
        var bitmap: Bitmap? = null
    }
}
