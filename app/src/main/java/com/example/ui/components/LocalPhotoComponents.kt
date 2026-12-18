package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.media.FarmPhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LocalPhotoThumbnail(
    photoPath: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    height: Dp = 128.dp
) {
    if (photoPath.isBlank()) return

    val bitmapState = produceState<Bitmap?>(initialValue = null, key1 = photoPath) {
        value = withContext(Dispatchers.IO) { FarmPhotoStorage.loadBitmap(photoPath) }
    }
    val bitmap = bitmapState.value ?: return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun PhotoPickerField(
    photoPath: String,
    prefix: String,
    testTag: String,
    onPhotoChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    FarmPhotoStorage.savePickedPhoto(context, uri, prefix)
                }
                if (savedPath != null) {
                    if (photoPath.isNotBlank() && photoPath != savedPath) {
                        FarmPhotoStorage.deletePhotoIfExists(photoPath)
                    }
                    onPhotoChanged(savedPath)
                }
            }
        }
    }

    val bitmapState = produceState<Bitmap?>(initialValue = null, key1 = photoPath) {
        value = if (photoPath.isBlank()) null else withContext(Dispatchers.IO) {
            FarmPhotoStorage.loadBitmap(photoPath)
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = {
                pickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = Icons.Filled.AddAPhoto,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (photoPath.isBlank()) "Agregar foto" else "Cambiar foto", maxLines = 1)
        }

        val bitmap = bitmapState.value
        if (bitmap != null) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Foto seleccionada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            IconButton(
                onClick = {
                    FarmPhotoStorage.deletePhotoIfExists(photoPath)
                    onPhotoChanged("")
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTag}_remove")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Quitar foto",
                    tint = Color(0xFFB34232)
                )
            }
        }
    }
}
