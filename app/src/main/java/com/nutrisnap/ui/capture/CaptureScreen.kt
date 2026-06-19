package com.nutrisnap.ui.capture

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.R
import com.nutrisnap.ui.components.EditableMealCard
import com.nutrisnap.ui.components.ErrorState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureScreen(vm: CaptureViewModel = hiltViewModel()) {
    val phase by vm.phase.collectAsState()
    val context = LocalContext.current
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var showDenied by remember { mutableStateOf(false) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) cameraUri?.let { vm.recognize(uriToJpegBytes(context, it)) }
    }
    val pickMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { vm.recognize(uriToJpegBytes(context, it)) }
    }
    val requestCamera = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val uri = createTempImageUri(context)
            cameraUri = uri
            takePicture.launch(uri)
        } else {
            showDenied = true
        }
    }

    fun startCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val uri = createTempImageUri(context)
            cameraUri = uri
            takePicture.launch(uri)
        } else {
            requestCamera.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_capture)) }) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when (val p = phase) {
                CapturePhase.Idle -> StartContent(
                    onCamera = { startCamera() },
                    onLibrary = {
                        pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                )
                CapturePhase.Recognizing -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.recognizing), Modifier.padding(top = 12.dp))
                }
                is CapturePhase.Editing -> EditableMealCard(
                    name = p.name, macros = p.macros,
                    onSave = { name, macros -> vm.save(name, macros) },
                    onCancel = { vm.reset() },
                )
                is CapturePhase.Failed -> ErrorState(stringResource(p.messageRes)) { vm.reset() }
            }
        }
    }

    if (showDenied) {
        AlertDialog(
            onDismissRequest = { showDenied = false },
            confirmButton = { TextButton({ showDenied = false }) { Text(stringResource(R.string.common_cancel)) } },
            text = { Text(stringResource(R.string.error_camera_denied)) },
        )
    }
}

@Composable
private fun StartContent(onCamera: () -> Unit, onLibrary: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.snap_to_log))
        Button(onClick = onCamera) { Text(stringResource(R.string.take_photo)) }
        OutlinedButton(onClick = onLibrary) { Text(stringResource(R.string.choose_library)) }
    }
}
