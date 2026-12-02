import GoogleMobileAds
import UIKit
import composeApp

/// Google ads for the gcadslib ad composables (iOS plan 6.7): banners (AdBanner) and native ads (AdNative*,
/// laid out by NativeAdHost). The Kotlin side asks for a view, shows it with UIKitView and calls reloadBanner /
/// reloadNativeAd every refreshTimer seconds. Views created before the SDK has started (consent first) wait in `pending`.
final class AdsBridge: NSObject, Ads_libIosAdsBridge {
    static let shared = AdsBridge()

    private var started = false
    private var pending: [UIView] = []

    func createBanner(adUnitId: String, widthDp: Int32, heightDp: Int32, listener: any Ads_libIosAdListener) -> UIView {
        let banner = BannerView(adSize: Self.adSize(widthDp: Int(widthDp), heightDp: Int(heightDp)))
        banner.adUnitID = adUnitId
        // BannerView.delegate is weak: the banner keeps its delegate alive.
        let delegate = BannerDelegate(listener)
        banner.delegate = delegate
        objc_setAssociatedObject(banner, &BannerDelegate.key, delegate, .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
        if started { load(banner) } else { pending.append(banner) }
        return banner
    }

    /// Google's named sizes. A custom size from adSizeFor(cgSize:) gets the closest smaller ad instead
    /// (a 728×90 request was filled with a 468×60 ad on iPad).
    private static func adSize(widthDp: Int, heightDp: Int) -> AdSize {
        switch (widthDp, heightDp) {
        case (320, 50): return AdSizeBanner
        case (320, 100): return AdSizeLargeBanner
        case (468, 60): return AdSizeFullBanner
        case (728, 90): return AdSizeLeaderboard
        case (300, 250): return AdSizeMediumRectangle
        default: return adSizeFor(cgSize: CGSize(width: widthDp, height: heightDp))
        }
    }

    func reloadBanner(view: UIView) {
        guard started, let banner = view as? BannerView, banner.window != nil,
              UIApplication.shared.applicationState == .active else { return }
        load(banner)
    }

    func createNativeAd(adUnitId: String, style: Ads_libIosNativeAdStyle, title: String, darkMode: Bool,
                        listener: any Ads_libIosAdListener) -> UIView {
        let host = NativeAdHost(adUnitId: adUnitId, style: style, title: title, darkMode: darkMode, listener: listener)
        if started { host.load() } else { pending.append(host) }
        return host
    }

    func reloadNativeAd(view: UIView) {
        guard started, let host = view as? NativeAdHost, host.window != nil,
              UIApplication.shared.applicationState == .active else { return }
        host.load()
    }

    func showPrivacyOptions() {
        AdsConsent.showPrivacyOptions()
    }

    /// Called once by AdsConsent after MobileAds has started.
    func adsStarted() {
        started = true
        for view in pending {
            if let banner = view as? BannerView { load(banner) }
            if let host = view as? NativeAdHost { host.load() }
        }
        pending.removeAll()
    }

    private func load(_ banner: BannerView) {
        banner.rootViewController = banner.window?.rootViewController ?? AdsConsent.rootViewController()
        banner.load(Request())
    }
}

private final class BannerDelegate: NSObject, BannerViewDelegate {
    nonisolated(unsafe) static var key: UInt8 = 0
    let listener: any Ads_libIosAdListener

    init(_ listener: any Ads_libIosAdListener) {
        self.listener = listener
    }

    func bannerViewDidReceiveAd(_ bannerView: BannerView) { listener.onAdLoaded() }
    func bannerViewDidRecordImpression(_ bannerView: BannerView) { listener.onAdImpression() }
    func bannerViewDidRecordClick(_ bannerView: BannerView) { listener.onAdClicked() }
    func bannerView(_ bannerView: BannerView, didFailToReceiveAdWithError error: Error) {
        listener.onAdFailed(message: error.localizedDescription)
    }
}
