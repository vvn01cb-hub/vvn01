package com.vvn01.ude.port;

import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.validation.ValidationReport;

/** Adapter boundary for schema and structural validation; implementations must not mutate payloads. */
public interface SchemaValidationPort {
    ValidationReport validate(ExchangeEnvelope envelope);
}
