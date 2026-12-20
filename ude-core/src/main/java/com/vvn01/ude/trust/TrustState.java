package com.vvn01.ude.trust;

/** Labels are independent event/state labels, not a linear trust ladder. */
public enum TrustState {
    UNKNOWN,
    SOURCE_VERIFIED,
    CONTENT_VALIDATED,
    HUMAN_APPROVED,
    DISPUTED,
    REJECTED
}
