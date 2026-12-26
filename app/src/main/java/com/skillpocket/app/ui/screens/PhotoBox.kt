package com.skillpocket.app.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PhotoBox() {
    val context = LocalContext.current
    val file = remember { File(context.filesDir, "profile_photo.jpg") }
    var photo by remember {
        mutableStateOf<Bitmap?>(BitmapFactory.decodeFile(file.path))
    }
    val scope = rememberCoroutineScope()

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                photo = withContext(Dispatchers.IO) {
                    runCatching { savePhoto(context, uri, file) }.getOrNull()
                } ?: photo
            }
        }
    }

    Box(
        modifier = Modifier
            .size(width = 105.dp, height = 135.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline)
            .clickable {
                picker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        val current = photo
        if (current != null) {
            Image(
                bitmap = current.asImageBitmap(),
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(tr("Add\nPhoto"), textAlign = TextAlign.Center)
        }
    }
}

private fun savePhoto(context: Context, uri: Uri, file: File): Bitmap {
    val source = if (Build.VERSION.SDK_INT >= 28) {
        ImageDecoder.decodeBitmap(
            ImageDecoder.createSource(context.contentResolver, uri)
        ) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetSampleSize(maxOf(1, info.size.width / 700))
        }
    } else {
        val options = BitmapFactory.Options().apply { inSampleSize = 4 }
        context.contentResolver.openInputStream(uri)!!.use {
            BitmapFactory.decodeStream(it, null, options)!!
        }
    }

    // Center crop to passport ratio (35 x 45)
    val width = minOf(source.width, source.height * 35 / 45)
    val height = minOf(source.height, width * 45 / 35)
    val cropped = Bitmap.createBitmap(
        source, (source.width - width) / 2, (source.height - height) / 2, width, height
    )
    val result = Bitmap.createScaledBitmap(cropped, 350, 450, true)
    file.outputStream().use { result.compress(Bitmap.CompressFormat.JPEG, 92, it) }
    return result
}
