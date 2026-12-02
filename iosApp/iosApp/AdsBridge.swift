import GoogleMobileAds
import UIKit
import composeApp

/// Google banner ads for the gcadslib ad composables (iOS plan 6.7).
/// The Kotlin side (gcadslib IosBannerAd) asks for a view, shows it with UIKitView and calls reloadBanner
/// every refreshTimer seconds. Banners created before the SDK has started (consent first) wait in `pending`.
final class AdsBridge: NSObject, Ads_libIosAdsBridge {
    static let shared = AdsBridge()

    private var started = false
    private var pending: [BannerView] = []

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

    func showPrivacyOptions() {
        AdsConsent.showPrivacyOptions()
    }

    /// Called once by AdsConsent after MobileAds has started.
    func adsStarted() {
        started = true
        pending.forEach(load)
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
