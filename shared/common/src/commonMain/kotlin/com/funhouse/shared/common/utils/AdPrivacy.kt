package com.funhouse.shared.common.utils

/**
 * True when the user must be able to change their ad consent (Google's consent form, EEA/UK).
 * Only iOS can return true (iOS plan 6.7.5): Android has no consent flow in FunHouse yet.
 */
expect val adPrivacyOptionsRequired: Boolean

/** Opens Google's ad consent form so the user can change their choices. Does nothing where not supported. */
expect fun showAdPrivacyOptions()
