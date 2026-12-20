package com.vvn01.ude.provenance;

/** Missing evidence is never silently upgraded to VERIFIED. */
public enum ProvenanceOutcome {
    VERIFIED, NOT_VERIFIED, INCOMPLETE, DISPUTED, NOT_APPLICABLE
}
