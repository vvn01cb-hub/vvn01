package com.scamtruth.keyword;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class KeywordEngine {
    private final KeywordNormalizer normalizer;
    private final KeywordDictionary dictionary;

    public KeywordEngine(KeywordNormalizer normalizer, KeywordDictionary dictionary) {
        this.normalizer = normalizer;
        this.dictionary = dictionary;
    }

    public List<KeywordMatch> match(String text) {
        String normalized = normalizer.normalize(text);
        List<KeywordMatch> matches = new ArrayList<>();

        for (Map.Entry<KeywordCategory, List<String>> entry : dictionary.all().entrySet()) {
            for (String keyword : entry.getValue()) {
                String normalizedKeyword = normalizer.normalize(keyword);
                if (normalized.contains(normalizedKeyword)) {
                    matches.add(new KeywordMatch(
                        entry.getKey(),
                        keyword,
                        normalizedKeyword,
                        weight(entry.getKey())
                    ));
                }
            }
        }
        return List.copyOf(matches);
    }

    private int weight(KeywordCategory category) {
        return switch (category) {
            case ISOLATION -> 25;
            case ACTION -> 25;
            case URGENCY -> 20;
            case FEAR -> 15;
            case AUTHORITY -> 10;
            case REWARD -> 10;
            case LOGIC -> 10;
            case VERIFICATION -> -15;
        };
    }
}
