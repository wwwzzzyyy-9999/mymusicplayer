package com.musicplayer.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.musicplayer.app.ui.navigation.AppNavGraph
import com.musicplayer.app.ui.theme.音乐播放器Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            音乐播放器Theme {
                AppNavGraph()
            }
        }
    }
}
