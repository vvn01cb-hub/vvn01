package com.scamtruth.terminal;

import com.scamtruth.input.InputCenter;
import com.scamtruth.integration.CanonicalInput;
import com.scamtruth.result.AnalysisResult;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;

class TerminalIngressServiceTests {
    @Test
    void everyTerminalDelegatesToTheSameCoreInputCenter() {
        InputCenter inputCenter = Mockito.mock(InputCenter.class);
        AnalysisResult result = Mockito.mock(AnalysisResult.class);
        Mockito.when(inputCenter.analyze(Mockito.any(CanonicalInput.class))).thenReturn(result);

        TerminalIngressService service = new TerminalIngressService(inputCenter);
        AnalysisResult actual = service.analyze(TerminalChannel.LINE, "case-1", "message");

        assertSame(result, actual);
        ArgumentCaptor<CanonicalInput> captor = ArgumentCaptor.forClass(CanonicalInput.class);
        verify(inputCenter).analyze(captor.capture());
        assertEquals("case-1", captor.getValue().caseId());
        assertEquals("message", captor.getValue().rawText());
        assertEquals(TerminalChannel.LINE, captor.getValue().channel());
    }

    @Test
    void terminalChannelIsTransportMetadataAndDoesNotChangeCoreCall() {
        InputCenter inputCenter = Mockito.mock(InputCenter.class);
        AnalysisResult result = Mockito.mock(AnalysisResult.class);
        Mockito.when(inputCenter.analyze(Mockito.any(CanonicalInput.class))).thenReturn(result);
        TerminalIngressService service = new TerminalIngressService(inputCenter);

        service.analyze(TerminalChannel.WEB, "case-2", "same");
        service.analyze(TerminalChannel.CARGO_CLI, "case-2", "same");
        service.analyze(TerminalChannel.MOBILE, "case-2", "same");

        ArgumentCaptor<CanonicalInput> captor = ArgumentCaptor.forClass(CanonicalInput.class);
        verify(inputCenter, Mockito.times(3)).analyze(captor.capture());
        assertEquals(List.of(TerminalChannel.WEB, TerminalChannel.CARGO_CLI, TerminalChannel.MOBILE),
            captor.getAllValues().stream().map(CanonicalInput::channel).toList());
        assertEquals(List.of("case-2", "case-2", "case-2"),
            captor.getAllValues().stream().map(CanonicalInput::caseId).toList());
    }
}
