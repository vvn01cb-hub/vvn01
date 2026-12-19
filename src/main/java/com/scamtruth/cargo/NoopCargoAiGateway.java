package com.scamtruth.cargo;

import org.springframework.stereotype.Service;

import java.util.List;

/** Default local-safe implementation when Cargo AI is not connected. */
@Service
public class NoopCargoAiGateway implements CargoAiGateway {
    @Override
    public CargoAiAssessment assess(CargoAiRequest request) {
        return new CargoAiAssessment(
            "NOT_CONNECTED",
            List.of(),
            List.of(),
            List.of("Connect Cargo AI only after authentication and workspace approval."),
            true,
            false
        );
    }
}
