package com.funhouse.shared.common.utils

import club.gepetto.gcadslib.IosAds

// Set by the app's Swift consent code (iosApp/AdsConsent.swift) after Google's consent check.
actual val adPrivacyOptionsRequired: Boolean get() = IosAds.privacyOptionsRequired

actual fun showAdPrivacyOptions() {
    IosAds.bridge?.showPrivacyOptions()
}
