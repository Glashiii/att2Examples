package ru.glashiii.att2examples

import android.content.Intent
import android.os.Bundle
import android.widget.Button

class MainActivity : DemoActivity(R.layout.activity_main) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        findViewById<Button>(R.id.open_file_example).setOnClickListener {
            startActivity(Intent(this, FileActivity::class.java))
        }
        findViewById<Button>(R.id.open_room_example).setOnClickListener {
            startActivity(Intent(this, NotesActivity::class.java))
        }
        findViewById<Button>(R.id.open_camera_example).setOnClickListener {
            startActivity(Intent(this, CameraActivity::class.java))
        }
    }
}
