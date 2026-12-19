package com.scamtruth.trace;
import java.util.List;
public record DecisionTrace(List<String> triggeredSignals,List<String> supportingReasons,List<String> counterFindings,List<String> unknowns,int evidenceCoverageScore,List<String> manipulationChain,List<String> verificationActions){}
