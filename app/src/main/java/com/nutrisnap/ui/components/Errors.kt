package com.nutrisnap.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nutrisnap.R
import com.nutrisnap.domain.AiError

/** Map any thrown error to a localized string resource. */
@StringRes
fun aiErrorRes(e: Throwable): Int = when (e) {
    is AiError.NoNetwork -> R.string.error_no_network
    is AiError.Unauthorized -> R.string.error_unauthorized
    is AiError.RecognitionFailed -> R.string.error_recognition_failed
    is AiError.BadResponse -> R.string.error_bad_response
    is AiError.Server -> R.string.error_server
    else -> R.string.error_server
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(24.dp),
    ) {
        Text(message, textAlign = TextAlign.Center)
        Button(onClick = onRetry) { Text(stringResource(R.string.common_retry)) }
    }
}
