package com.example.notes.ui

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.davemorrissey.labs.subscaleview.ImageSource
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView
import com.example.notes.R
import com.example.notes.utilits.IntentConstants

class ImageActivity : AppCompatActivity() {
    var imgOrientation = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val blackSurface = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = blackSurface, navigationBarStyle = blackSurface)
        setContentView(R.layout.activity_image)
        WindowCompat.getInsetsController(window, window.decorView)
            .hide(WindowInsetsCompat.Type.statusBars())

        val content = findViewById<View>(R.id.image_root)
        ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
            val safe = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }

        val erlImage = findViewById<SubsamplingScaleImageView>(R.id.erlImage)
        val i = intent
        erlImage?.setImage(ImageSource.uri(Uri.parse(i.getStringExtra(IntentConstants.URI_KEY))))


        val turnBtn = findViewById<ImageButton>(R.id.turnBtn)
        turnBtn.setOnClickListener {
            if(imgOrientation>=270) {
                imgOrientation=0
                erlImage.orientation = imgOrientation
            }
            else{
                imgOrientation += 90
                erlImage.orientation = imgOrientation
            }
        }
        val back = findViewById<ImageButton>(R.id.return_to_note)
        back.setOnClickListener {
            onBackPressed()
        }

    }
}