package com.funhouse.shared.common.utils

import androidx.compose.runtime.Composable

@Composable
actual fun CommonBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // No system back button on iOS; navigation uses on-screen controls.
}
