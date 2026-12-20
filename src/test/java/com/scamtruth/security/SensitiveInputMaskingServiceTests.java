package com.scamtruth.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SensitiveInputMaskingServiceTests {
    private final SensitiveInputMaskingService service = new SensitiveInputMaskingService();

    @Test
    void masksTaiwanIdentityNumber() {
        var result = service.mask("身分證字號 A123456789");
        assertThat(result.masked()).isTrue();
        assertThat(result.sanitizedText()).doesNotContain("A123456789");
    }

    @Test
    void masksLabeledBankAccountAndOtp() {
        var result = service.mask("銀行帳號：123456789012；OTP: 839201");
        assertThat(result.sanitizedText()).doesNotContain("123456789012");
        assertThat(result.sanitizedText()).doesNotContain("839201");
        assertThat(result.maskedItemCount()).isEqualTo(2);
    }

    @Test
    void masksLuhnValidCardNumberButKeepsOrdinaryNumber() {
        var result = service.mask("卡號 4111 1111 1111 1111，案件編號 20261220");
        assertThat(result.sanitizedText()).doesNotContain("4111 1111 1111 1111");
        assertThat(result.sanitizedText()).contains("20261220");
    }

    @Test
    void leavesOrdinaryTextUnchanged() {
        var result = service.mask("對方要求先匯款才能解除提款限制");
        assertThat(result.masked()).isFalse();
        assertThat(result.sanitizedText()).isEqualTo("對方要求先匯款才能解除提款限制");
    }
}
