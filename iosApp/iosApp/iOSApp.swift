import SwiftUI
import composeApp

@main
struct iOSApp: App {
    init() {
        AnalyticsBridge.start()
        // Ads (iOS plan 6.7): register the Swift bridge before Compose starts, so the ad composables find it.
        IosAdsSetupKt.registerIosAdsBridge(
            bridge: AdsBridge.shared,
            bannerAdUnitId: Bundle.main.object(forInfoDictionaryKey: "GCBannerAdUnitId") as? String,
            nativeAdUnitId: Bundle.main.object(forInfoDictionaryKey: "GCNativeAdUnitId") as? String)
    }

    var body: some Scene {
        WindowGroup {
            // Compose handles all insets (safe area, keyboard) itself.
            ContentView().ignoresSafeArea(.all)
                // Consent form, tracking prompt, then ads. Runs once (AdsConsent.start is guarded).
                .onReceive(NotificationCenter.default.publisher(for: UIApplication.didBecomeActiveNotification)) { _ in
                    AdsConsent.start()
                }
        }
    }
}

struct ContentView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
