package com.vvn01.ude.contract;

import com.vvn01.ude.common.DomainException;
import java.util.regex.Pattern;

/** Strict semantic version value object (major.minor.patch, optional prerelease/build). */
public record ContractVersion(String value) {
    private static final Pattern SEMVER = Pattern.compile(
        "^(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)(?:-[0-9A-Za-z.-]+)?(?:\\+[0-9A-Za-z.-]+)?$");

    public ContractVersion {
        if (value == null || !SEMVER.matcher(value).matches()) {
            throw new DomainException("UDE-DOM-003", "Malformed semantic contract version");
        }
    }
}
