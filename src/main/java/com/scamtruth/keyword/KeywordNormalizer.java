package com.scamtruth.keyword;

import org.springframework.stereotype.Service;

@Service
public class KeywordNormalizer {

    public String normalize(String text) {
        if (text == null) return "";

        return text
            .replace('　', ' ')
            .replace('，', ',')
            .replace('。', '.')
            .replace('！', '!')
            .replace('？', '?')
            .replace('：', ':')
            .replace('；', ';')
            .replace("Ａ", "A")
            .replace("Ｂ", "B")
            .replace("Ｃ", "C")
            .replace("Ｄ", "D")
            .replace("Ｅ", "E")
            .replace("Ｆ", "F")
            .trim()
            .replaceAll("\\s+", " ");
    }
}
