package com.gepetto.funhouse

import club.gepetto.gcadslib.IosAds
import club.gepetto.gcadslib.IosAdsBridge

// Called from Swift (iosApp). gcadslib is not exported from the framework: exporting the whole library fails
// to link. These functions give Swift what it needs; IosAdsBridge and IosAdListener still appear in the
// framework header because they are used here. See iOS plan 6.7.5.

/** Registers the Swift ads bridge. Call before MainViewController(). A null or blank ad unit keeps Google's test unit. */
fun registerIosAdsBridge(bridge: IosAdsBridge, bannerAdUnitId: String?, nativeAdUnitId: String?) {
    IosAds.bridge = bridge
    if (!bannerAdUnitId.isNullOrBlank()) IosAds.defaultBannerAdUnitId = bannerAdUnitId
    if (!nativeAdUnitId.isNullOrBlank()) IosAds.defaultNativeAdUnitId = nativeAdUnitId
}

/** Set after Google's consent check: true when the user must be able to change consent (EEA/UK). */
fun setIosAdPrivacyOptionsRequired(required: Boolean) {
    IosAds.privacyOptionsRequired = required
}
