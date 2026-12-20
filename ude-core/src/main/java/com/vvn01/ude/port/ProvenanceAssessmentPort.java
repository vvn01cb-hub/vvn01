package com.vvn01.ude.port;

import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.provenance.ProvenanceReport;

/** Adapter boundary for source and transformation-chain assessment. */
public interface ProvenanceAssessmentPort {
    ProvenanceReport assess(ExchangeEnvelope envelope);
}
