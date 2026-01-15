package com.example.myapplication

import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.tv.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.ui.PlayerView
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import com.example.myapplication.ui.theme.MyApplicationTheme
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.tv.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme() {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape
                ) {
                    //Greeting("Android")
                    // 예시: VideoPlayerScreen 호출 시
                    VideoPlayerScreen(url = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4")
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun VideoPlayerScreen(url: String) {
    val context = LocalContext.current
    val bookmarks = remember { mutableStateListOf<Long>() }

    // 1. 포커스 제어용 리퀘스터 생성
    val buttonFocusRequester = remember { FocusRequester() }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(url)
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 2. 플레이어 영역
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = true
                }
            },
            modifier = Modifier
                .fillMaxSize()
                // 핵심: 여기서 D-pad 신호를 버튼으로 강제 전달합니다.
                .focusProperties {
                    right = buttonFocusRequester
                    down = buttonFocusRequester
                }
        )

        // 3. 버튼 영역
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 100.dp, end = 50.dp)
        ) {
            Button(
                onClick = {
                    val currentPos = exoPlayer.currentPosition
                    bookmarks.add(currentPos)
                    Toast.makeText(context, "장면 기록 완료!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .width(180.dp)
                    // 이 버튼이 아까 지정한 '길'의 목적지임을 선언합니다.
                    .focusRequester(buttonFocusRequester)
            ) {
                Text("현재 장면 기록")
            }
        }
    }

    // 화면이 켜지자마자 버튼에 포커스를 주고 싶다면 사용 (선택 사항)
    // LaunchedEffect(Unit) { buttonFocusRequester.requestFocus() }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyApplicationTheme() {
        Greeting("Android")
    }
}