package com.scamtruth.cargo;

/** Immutable safety policy for AI-assisted learning. */
public final class CargoLearningPolicy {
    private CargoLearningPolicy() {}

    public static final boolean LEARNING_ONLY = true;
    public static final boolean AUTO_APPLY = false;
    public static final boolean HUMAN_CONFIRMATION_REQUIRED = true;
    public static final boolean AI_OUTPUT_IS_EVIDENCE = false;
    public static final boolean AI_OUTPUT_IS_VERDICT = false;
    public static final boolean UNKNOWN_MAY_BE_CLEARED_BY_AI = false;
}
