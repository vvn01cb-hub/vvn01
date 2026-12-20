package com.scamtruth.security;

import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Server-side last-line-of-defence for sensitive values before case analysis or persistence.
 * The browser should run equivalent masking before submission; this service is mandatory
 * because clients cannot be trusted to enforce privacy controls.
 */
@Service
public class SensitiveInputMaskingService {
    private static final String MASK = "[已遮罩敏感資訊]";
    private static final Pattern TAIWAN_ID = Pattern.compile("(?i)(?<![A-Z0-9])[A-Z][12]\\d{8}(?!\\d)");
    private static final Pattern LABELED_BANK = Pattern.compile(
        "(?i)(銀行帳號|帳號|bank\\s*account|account\\s*(?:no\\.?|number))\\s*[:：#]?\\s*([0-9][0-9\\- ]{5,28}[0-9])");
    private static final Pattern LABELED_SECRET = Pattern.compile(
        "(?i)(密碼|password|passcode|otp|驗證碼|簡訊碼|安全碼)\\s*[:：=：]?\\s*([A-Za-z0-9!@#$%^&*_-]{4,})");
    private static final Pattern DIGIT_RUN = Pattern.compile("(?<!\\d)(?:\\d[ -]?){13,19}(?!\\d)");

    public MaskingResult mask(String input) {
        if (input == null || input.isEmpty()) {
            return new MaskingResult(input, false, 0);
        }
        String value = input;
        int count = 0;

        Matcher idMatcher = TAIWAN_ID.matcher(value);
        StringBuffer idBuffer = new StringBuffer();
        while (idMatcher.find()) {
            idMatcher.appendReplacement(idBuffer, Matcher.quoteReplacement(MASK));
            count++;
        }
        idMatcher.appendTail(idBuffer);
        value = idBuffer.toString();

        Matcher bankMatcher = LABELED_BANK.matcher(value);
        StringBuffer bankBuffer = new StringBuffer();
        while (bankMatcher.find()) {
            bankMatcher.appendReplacement(bankBuffer,
                Matcher.quoteReplacement(bankMatcher.group(1) + ": " + MASK));
            count++;
        }
        bankMatcher.appendTail(bankBuffer);
        value = bankBuffer.toString();

        Matcher secretMatcher = LABELED_SECRET.matcher(value);
        StringBuffer secretBuffer = new StringBuffer();
        while (secretMatcher.find()) {
            secretMatcher.appendReplacement(secretBuffer,
                Matcher.quoteReplacement(secretMatcher.group(1) + ": " + MASK));
            count++;
        }
        secretMatcher.appendTail(secretBuffer);
        value = secretBuffer.toString();

        Matcher cardMatcher = DIGIT_RUN.matcher(value);
        StringBuffer cardBuffer = new StringBuffer();
        while (cardMatcher.find()) {
            String candidate = cardMatcher.group().replaceAll("[^0-9]", "");
            if (isLuhnValid(candidate)) {
                cardMatcher.appendReplacement(cardBuffer, Matcher.quoteReplacement(MASK));
                count++;
            } else {
                cardMatcher.appendReplacement(cardBuffer, Matcher.quoteReplacement(cardMatcher.group()));
            }
        }
        cardMatcher.appendTail(cardBuffer);
        value = cardBuffer.toString();

        return new MaskingResult(value, count > 0, count);
    }

    private boolean isLuhnValid(String digits) {
        int sum = 0;
        boolean doubleDigit = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int n = digits.charAt(i) - '0';
            if (doubleDigit) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            doubleDigit = !doubleDigit;
        }
        return sum % 10 == 0;
    }

    public record MaskingResult(String sanitizedText, boolean masked, int maskedItemCount) {}
}
