package com.scamtruth.keyword;

public record KeywordMatch(
    KeywordCategory category,
    String keyword,
    String normalizedKeyword,
    int weight
) {}
