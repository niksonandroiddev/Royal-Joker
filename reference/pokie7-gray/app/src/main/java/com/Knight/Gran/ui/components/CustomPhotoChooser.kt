package com.Knight.Gran.ui.components

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.dhaval2404.imagepicker.ImagePicker
import com.Knight.Gran.ui.views.screens.pokie.seven.SevenS.photoPath

@Composable
fun CustomPhotoChooser(
    fetchResultLauncher: ActivityResultLauncher<Intent>,
    onDismiss: () -> Unit,
    isVisible: Boolean
) {
    if (!isVisible) return

    val activity = LocalActivity.current as ComponentActivity
    val options = listOf("Choose from gallery", "Take photo")

    AlertDialog(
        onDismissRequest = {
            if (photoPath != null) {
                photoPath?.onReceiveValue(null)
                photoPath = null
            }
            onDismiss()
        },
        title = { Text("Photo Chooser") },
        text = {
            Column {
                options.forEachIndexed { index, option ->
                    Text(
                        text = option,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .clickable {
                                when (index) {
                                    0 -> ImagePicker.with(activity)
                                        .galleryOnly()
                                        .createIntent { intent -> fetchResultLauncher.launch(intent) }

                                    1 -> ImagePicker.with(activity)
                                        .cameraOnly()
                                        .createIntent { intent -> fetchResultLauncher.launch(intent) }
                                }
                                onDismiss()
                            }
                    )
                }
            }
        },
        confirmButton = {}
    )
}