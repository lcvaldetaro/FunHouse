import GoogleMobileAds
import UIKit
import composeApp

/// A Google native ad for the gcadslib AdNative* composables, laid out like ads-lib's Android
/// NativeAdViewCompose* layouts: same sizes, fonts, spacing, colors and parts (iOS plan 6.7).
/// Banner, LargeBanner, FullBanner and Leaderboard are one row (icon, text, button); MediumRectangle is a
/// card with a header, body, media and a footer with store details and the button.
/// Google's NativeAdView records clicks and impressions on the views registered with it, and adds the AdChoices icon.
final class NativeAdHost: UIView, NativeAdLoaderDelegate, NativeAdDelegate {
    private let adUnitId: String
    private let title: String
    private let listener: any Ads_libIosAdListener
    private let adView = NativeAdView()
    private var loader: AdLoader?
    private var contentPadding: CGFloat = 0

    private let iconView = UIImageView()
    private let headlineLabel = UILabel()
    private let advertiserLabel = UILabel()
    private let bodyLabel = UILabel()
    private let buttonLabel = PaddedLabel()
    private let mediaView = MediaView()
    private let ratingLabel = UILabel()
    private let storeLabel = UILabel()

    /// Sizes from the Android layouts (sp and dp are points here).
    private struct Spec {
        var width: CGFloat, height: CGFloat
        var icon: CGFloat, padding: CGFloat, margin: CGFloat
        var headline: CGFloat, advertiser: CGFloat, body: CGFloat
        var button: CGFloat, buttonHeight: CGFloat, buttonPadding: CGFloat
    }

    init(adUnitId: String, style: Ads_libIosNativeAdStyle, title: String, darkMode: Bool,
         listener: any Ads_libIosAdListener) {
        self.adUnitId = adUnitId
        self.title = title
        self.listener = listener
        super.init(frame: CGRect(x: 0, y: 0, width: CGFloat(style.widthDp), height: CGFloat(style.heightDp)))
        backgroundColor = .clear
        build(style: style.name, dark: darkMode)
        isHidden = true // Until an ad arrives, like Android (nothing drawn before the first ad).
    }

    required init?(coder: NSCoder) { fatalError("init(coder:) is not used") }

    // MARK: Loading

    func load() {
        let root = window?.rootViewController ?? AdsConsent.rootViewController()
        if loader == nil {
            let loader = AdLoader(adUnitID: adUnitId, rootViewController: root, adTypes: [.native], options: nil)
            loader.delegate = self
            self.loader = loader
        }
        guard let loader, !loader.isLoading else { return }
        loader.load(Request())
    }

    func adLoader(_ adLoader: AdLoader, didReceive nativeAd: NativeAd) {
        nativeAd.delegate = self
        nativeAd.rootViewController = window?.rootViewController ?? AdsConsent.rootViewController()
        show(nativeAd)
        isHidden = false
        listener.onAdLoaded()
    }

    func adLoader(_ adLoader: AdLoader, didFailToReceiveAdWithError error: Error) {
        listener.onAdFailed(message: error.localizedDescription)
    }

    func nativeAdDidRecordImpression(_ nativeAd: NativeAd) { listener.onAdImpression() }
    func nativeAdDidRecordClick(_ nativeAd: NativeAd) { listener.onAdClicked() }

    private func show(_ ad: NativeAd) {
        headlineLabel.text = ad.headline
        bodyLabel.text = ad.body
        buttonLabel.text = ad.callToAction ?? "View"
        iconView.image = ad.icon?.image
        iconView.isHidden = ad.icon == nil
        if let advertiser = ad.advertiser, !advertiser.trimmingCharacters(in: .whitespaces).isEmpty {
            advertiserLabel.text = "\(title) • \(advertiser)"
        } else {
            advertiserLabel.text = title
        }
        ratingLabel.text = ad.starRating.map { "Rating: \($0)" }
        ratingLabel.isHidden = ad.starRating == nil
        let details = [ad.store, ad.price].compactMap { $0 }.filter { !$0.isEmpty }.joined(separator: " • ")
        storeLabel.text = details
        storeLabel.isHidden = details.isEmpty
        mediaView.mediaContent = ad.mediaContent
        // Set last: NativeAdView registers the asset views when the ad is set.
        adView.nativeAd = ad
    }

    // MARK: Layout

    private func build(style: String, dark: Bool) {
        let fg: UIColor = dark ? .white : .black
        let bg: UIColor = dark ? .black : .white

        adView.backgroundColor = bg
        adView.layer.cornerRadius = 12
        adView.clipsToBounds = true
        adView.frame = bounds
        adView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        addSubview(adView)

        iconView.contentMode = .scaleAspectFill
        iconView.layer.cornerRadius = 8
        iconView.clipsToBounds = true
        for label in [headlineLabel, advertiserLabel, bodyLabel, ratingLabel, storeLabel] {
            label.textColor = fg
            label.numberOfLines = 1
            label.lineBreakMode = .byTruncatingTail
        }
        buttonLabel.backgroundColor = fg
        buttonLabel.textColor = bg
        buttonLabel.textAlignment = .center
        buttonLabel.layer.cornerRadius = 6
        buttonLabel.clipsToBounds = true
        // The SDK handles taps on registered asset views; the views themselves must not.
        buttonLabel.isUserInteractionEnabled = false

        let content: UIView
        switch style {
        case "Banner":
            content = row(Spec(width: 320, height: 50, icon: 32, padding: 4, margin: 6, headline: 12, advertiser: 9,
                               body: 0, button: 10, buttonHeight: 28, buttonPadding: 6), withBody: false)
        case "LargeBanner":
            content = row(Spec(width: 320, height: 100, icon: 48, padding: 8, margin: 8, headline: 13, advertiser: 9,
                               body: 11, button: 11, buttonHeight: 36, buttonPadding: 8), withBody: true)
        case "FullBanner":
            content = row(Spec(width: 468, height: 60, icon: 40, padding: 6, margin: 8, headline: 13, advertiser: 10,
                               body: 0, button: 11, buttonHeight: 32, buttonPadding: 10), withBody: false)
        case "Leaderboard":
            content = leaderboard(Spec(width: 728, height: 90, icon: 40, padding: 8, margin: 10, headline: 13,
                                       advertiser: 10, body: 11, button: 11, buttonHeight: 36, buttonPadding: 12))
        default:
            content = mediumRectangle(Spec(width: 300, height: 250, icon: 40, padding: 8, margin: 6, headline: 13,
                                           advertiser: 10, body: 11, button: 11, buttonHeight: 36, buttonPadding: 10))
        }
        content.translatesAutoresizingMaskIntoConstraints = false
        adView.addSubview(content)
        let pad = contentPadding
        NSLayoutConstraint.activate([
            content.leadingAnchor.constraint(equalTo: adView.leadingAnchor, constant: pad),
            content.trailingAnchor.constraint(equalTo: adView.trailingAnchor, constant: -pad),
            content.topAnchor.constraint(equalTo: adView.topAnchor, constant: pad),
            content.bottomAnchor.constraint(equalTo: adView.bottomAnchor, constant: -pad),
        ])

        adView.iconView = iconView
        adView.headlineView = headlineLabel
        adView.advertiserView = advertiserLabel
        adView.callToActionView = buttonLabel
        if bodyLabel.superview != nil { adView.bodyView = bodyLabel }
        if mediaView.superview != nil {
            adView.mediaView = mediaView
            adView.starRatingView = ratingLabel
            adView.storeView = storeLabel
        }
    }

    /// Banner, LargeBanner, FullBanner: icon | headline, (body), advertiser | button.
    private func row(_ spec: Spec, withBody: Bool) -> UIView {
        styleCommon(spec)
        var lines: [UIView] = [headlineLabel]
        if withBody { lines.append(bodyLabel) }
        lines.append(advertiserLabel)
        let text = stack(lines, axis: .vertical, spacing: 0)
        let row = stack([iconView, text, buttonLabel], axis: .horizontal, spacing: spec.margin)
        row.alignment = .center
        contentPadding = spec.padding
        size(iconView, spec.icon, spec.icon)
        buttonLabel.heightAnchor.constraint(equalToConstant: spec.buttonHeight).isActive = true
        text.setContentHuggingPriority(.defaultLow, for: .horizontal)
        text.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        return row
    }

    /// Leaderboard: icon | headline, advertiser (160 wide) | body (2 lines) | button.
    private func leaderboard(_ spec: Spec) -> UIView {
        styleCommon(spec)
        bodyLabel.numberOfLines = 2
        let text = stack([headlineLabel, advertiserLabel], axis: .vertical, spacing: 0)
        text.widthAnchor.constraint(equalToConstant: 160).isActive = true
        let row = stack([iconView, text, bodyLabel, buttonLabel], axis: .horizontal, spacing: spec.margin)
        row.alignment = .center
        row.setCustomSpacing(15, after: bodyLabel)
        contentPadding = spec.padding
        size(iconView, spec.icon, spec.icon)
        buttonLabel.heightAnchor.constraint(equalToConstant: spec.buttonHeight).isActive = true
        bodyLabel.setContentHuggingPriority(.defaultLow, for: .horizontal)
        bodyLabel.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        return row
    }

    /// MediumRectangle: icon | headline, advertiser / body / media (120 tall) / rating, store • price | button.
    private func mediumRectangle(_ spec: Spec) -> UIView {
        styleCommon(spec)
        ratingLabel.font = .systemFont(ofSize: 10)
        storeLabel.font = .systemFont(ofSize: 10)
        let titles = stack([headlineLabel, advertiserLabel], axis: .vertical, spacing: 0)
        let header = stack([iconView, titles], axis: .horizontal, spacing: spec.margin)
        header.alignment = .center
        size(iconView, spec.icon, spec.icon)
        mediaView.backgroundColor = UIColor(white: 0.53, alpha: 0.03)
        mediaView.layer.cornerRadius = 12
        mediaView.clipsToBounds = true
        mediaView.heightAnchor.constraint(equalToConstant: 120).isActive = true
        let details = stack([ratingLabel, storeLabel], axis: .vertical, spacing: 0)
        let footer = stack([details, buttonLabel], axis: .horizontal, spacing: spec.margin)
        footer.alignment = .center
        buttonLabel.heightAnchor.constraint(equalToConstant: spec.buttonHeight).isActive = true
        details.setContentHuggingPriority(.defaultLow, for: .horizontal)
        let card = stack([header, bodyLabel, mediaView, footer], axis: .vertical, spacing: spec.margin / 2)
        card.alignment = .fill
        contentPadding = spec.padding
        // Spare height goes below the footer, as on Android (content at the top of the card).
        let spacer = UIView()
        spacer.setContentHuggingPriority(.defaultLow, for: .vertical)
        card.addArrangedSubview(spacer)
        return card
    }

    private func styleCommon(_ spec: Spec) {
        headlineLabel.font = .boldSystemFont(ofSize: spec.headline)
        advertiserLabel.font = .systemFont(ofSize: spec.advertiser)
        if spec.body > 0 { bodyLabel.font = .systemFont(ofSize: spec.body) }
        buttonLabel.font = .systemFont(ofSize: spec.button)
        buttonLabel.insets = UIEdgeInsets(top: 0, left: spec.buttonPadding, bottom: 0, right: spec.buttonPadding)
        buttonLabel.setContentHuggingPriority(.required, for: .horizontal)
        buttonLabel.setContentCompressionResistancePriority(.required, for: .horizontal)
    }

    private func stack(_ views: [UIView], axis: NSLayoutConstraint.Axis, spacing: CGFloat) -> UIStackView {
        let stack = UIStackView(arrangedSubviews: views)
        stack.axis = axis
        stack.spacing = spacing
        return stack
    }

    private func size(_ view: UIView, _ width: CGFloat, _ height: CGFloat) {
        view.translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activate([
            view.widthAnchor.constraint(equalToConstant: width),
            view.heightAnchor.constraint(equalToConstant: height),
        ])
    }
}

/// A label with inner padding (the call-to-action "button"; the SDK, not the label, handles its taps).
private final class PaddedLabel: UILabel {
    var insets = UIEdgeInsets.zero

    override func drawText(in rect: CGRect) {
        super.drawText(in: rect.inset(by: insets))
    }

    override var intrinsicContentSize: CGSize {
        let size = super.intrinsicContentSize
        return CGSize(width: size.width + insets.left + insets.right, height: size.height + insets.top + insets.bottom)
    }
}
