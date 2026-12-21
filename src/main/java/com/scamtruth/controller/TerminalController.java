package com.scamtruth.controller;

import com.scamtruth.result.AnalysisResult;
import com.scamtruth.terminal.TerminalChannel;
import com.scamtruth.terminal.TerminalIngressService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/terminals")
public class TerminalController {
    private final TerminalIngressService ingress;

    public TerminalController(TerminalIngressService ingress) {
        this.ingress = ingress;
    }

    @PostMapping("/{channel}/analyze")
    public AnalysisResult analyze(@PathVariable TerminalChannel channel,
                                  @Valid @RequestBody TerminalRequest request) {
        return ingress.analyze(channel, request.caseId(), request.text());
    }

    public record TerminalRequest(
        @NotBlank @Size(max = 128) String caseId,
        @NotBlank @Size(max = 10000) String text
    ) {}
}
