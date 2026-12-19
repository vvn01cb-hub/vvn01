package com.scamtruth.terminal;

import com.scamtruth.input.InputCenter;
import com.scamtruth.integration.CanonicalInput;
import com.scamtruth.result.AnalysisResult;
import org.springframework.stereotype.Service;

@Service
public class TerminalIngressService {
    private final InputCenter inputCenter;

    public TerminalIngressService(InputCenter inputCenter) {
        this.inputCenter = inputCenter;
    }

    public AnalysisResult analyze(TerminalChannel channel, String caseId, String text) {
        if (channel == null) throw new IllegalArgumentException("terminal channel 不可為空");
        return inputCenter.analyze(CanonicalInput.terminal(channel, caseId, text));
    }
}
