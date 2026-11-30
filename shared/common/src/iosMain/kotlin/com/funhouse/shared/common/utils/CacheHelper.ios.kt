package com.funhouse.shared.common.utils

import org.jetbrains.compose.resources.StringResource

// Filled once by initStringCache() (MainView), then only read.
actual fun getCacheMap(): MutableMap<StringResource, String> = mutableMapOf()
