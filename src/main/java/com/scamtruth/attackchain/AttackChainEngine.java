package com.scamtruth.attackchain;

import com.scamtruth.dna.ScamDnaEngine.ScamDnaResult;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AttackChainEngine {
    public AttackChainResult analyze(ScamDnaResult dna) {
        var chain = new java.util.ArrayList<String>();
        if (dna.authority()) chain.add("AUTHORITY");
        if (dna.fear()) chain.add("FEAR");
        if (dna.reward()) chain.add("REWARD");
        if (dna.urgency()) chain.add("URGENCY");
        if (dna.isolation()) chain.add("ISOLATION");
        if (dna.action()) chain.add("ACTION");
        return new AttackChainResult(List.copyOf(chain), chain.size() >= 3, chain.size() >= 5);
    }
    public record AttackChainResult(List<String> stages, boolean chained, boolean strongChain) {}
}
