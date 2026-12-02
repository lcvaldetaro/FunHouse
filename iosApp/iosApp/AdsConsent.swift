import AppTrackingTransparency
import GoogleMobileAds
import UIKit
import UserMessagingPlatform
import composeApp

/// Consent, then ads (iOS plan 6.7.5): Google's consent form (UMP, shown only where the law requires it),
/// then Apple's tracking prompt (ATT), then MobileAds.start. Banners wait in AdsBridge until ads have started.
enum AdsConsent {
    private static var startedConsent = false
    private static var startedAds = false

    /// Runs once, when the app first becomes active (ATT can only be shown to an active app).
    static func start() {
        guard !startedConsent else { return }
        startedConsent = true

        // Consent given on an earlier launch: start ads now, without waiting for the network check.
        if ConsentInformation.shared.canRequestAds { startAds() }

        ConsentInformation.shared.requestConsentInfoUpdate(with: RequestParameters()) { error in
            if let error {
                print("AdsConsent: consent info update failed: \(error.localizedDescription)")
            }
            ConsentForm.loadAndPresentIfRequired(from: rootViewController()) { formError in
                if let formError {
                    print("AdsConsent: consent form failed: \(formError.localizedDescription)")
                }
                IosAdsSetupKt.setIosAdPrivacyOptionsRequired(
                    required: ConsentInformation.shared.privacyOptionsRequirementStatus == .required)
                requestTracking {
                    if ConsentInformation.shared.canRequestAds { startAds() }
                }
            }
        }
    }

    /// Google's form where the user can change consent (the "Privacy choices" button on Profile).
    static func showPrivacyOptions() {
        ConsentForm.presentPrivacyOptionsForm(from: rootViewController()) { error in
            if let error {
                print("AdsConsent: privacy options form failed: \(error.localizedDescription)")
            }
        }
    }

    static func rootViewController() -> UIViewController? {
        UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap { $0.windows }
            .first { $0.isKeyWindow }?
            .rootViewController
    }

    private static func requestTracking(then done: @escaping () -> Void) {
        guard ATTrackingManager.trackingAuthorizationStatus == .notDetermined else {
            done()
            return
        }
        ATTrackingManager.requestTrackingAuthorization { _ in
            DispatchQueue.main.async { done() }
        }
    }

    private static func startAds() {
        guard !startedAds else { return }
        startedAds = true
        MobileAds.shared.start { _ in
            DispatchQueue.main.async { AdsBridge.shared.adsStarted() }
        }
    }
}
