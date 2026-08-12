package com.Knight.Gran.ui.views.screens.launch

import android.os.Process
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Knight.Gran.R
import com.Knight.Gran.ui.components.Anim
import com.Knight.Gran.ui.components.ConnectionDialog
import com.Knight.Gran.ui.components.Bg
import com.Knight.Gran.ui.theme.Typography
import com.Knight.Gran.utils.content.Content.getText
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.koin.androidx.compose.koinViewModel

@Composable
fun LaunchScreen(
    start: () -> Unit,
    end: (pokie: String) -> Unit,
    vm: LaunchViewModel = koinViewModel()
) {
    val text = rememberStartScreenText()
    var showInternetDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {}

    LaunchedEffect(Unit) {
        vm.event.collect { event ->
            when (event) {
                is LaunchEvent.Po -> start()
                is LaunchEvent.Ki -> showInternetDialog = true
                is LaunchEvent.E -> end(event.po)
            }
        }
    }

    StartScreenContent(text = text)

    if (showInternetDialog) ConnectionDialog { Process.killProcess(Process.myPid()) }
}

@Composable
fun StartScreenContent(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Bg(
            videoResId = R.raw.bg,
            placeholderResId = R.drawable.bg1
        )

        Image(
            painter = painterResource(R.drawable.main_tv),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp)
                .width(350.dp)
                .height(200.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 30.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Anim()
        }
        Text(
            text,
            style = Typography.bodyLarge.copy(
                color = colorResource(R.color.white),
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
                shadow = Shadow(
                    color = colorResource(R.color.black),
                    offset = Offset(x = 4f, y = 4f),
                    blurRadius = 4f
                )
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp)
        )
    }
}

@Composable
fun rememberStartScreenText(): String {
    var text by remember { mutableStateOf(getText()) }

    LaunchedEffect(Unit) {
        while (isActive) {
            delay(3000)
            text = getText()
        }
    }

    return text
}
