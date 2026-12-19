package com.scamtruth.terminal;

import com.scamtruth.input.InputCenter;
import com.scamtruth.result.AnalysisResult;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;

class TerminalIngressServiceTests {
    @Test
    void everyTerminalDelegatesToTheSameCoreInputCenter() {
        InputCenter inputCenter = Mockito.mock(InputCenter.class);
        AnalysisResult result = Mockito.mock(AnalysisResult.class);
        Mockito.when(inputCenter.analyze("case-1", "message")).thenReturn(result);

        TerminalIngressService service = new TerminalIngressService(inputCenter);
        AnalysisResult actual = service.analyze(TerminalChannel.LINE, "case-1", "message");

        assertSame(result, actual);
        verify(inputCenter).analyze("case-1", "message");
    }

    @Test
    void terminalChannelIsTransportMetadataAndDoesNotChangeCoreCall() {
        InputCenter inputCenter = Mockito.mock(InputCenter.class);
        AnalysisResult result = Mockito.mock(AnalysisResult.class);
        Mockito.when(inputCenter.analyze("case-2", "same")).thenReturn(result);
        TerminalIngressService service = new TerminalIngressService(inputCenter);

        service.analyze(TerminalChannel.WEB, "case-2", "same");
        service.analyze(TerminalChannel.CARGO_CLI, "case-2", "same");
        service.analyze(TerminalChannel.MOBILE, "case-2", "same");

        verify(inputCenter, Mockito.times(3)).analyze("case-2", "same");
    }
}
