package com.scamtruth.keyword;

import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class KeywordDictionary {
    private final Map<KeywordCategory, List<String>> keywords =
        new EnumMap<>(KeywordCategory.class);

    public KeywordDictionary() {
        keywords.put(KeywordCategory.AUTHORITY,
            List.of("銀行", "警察", "政府", "法院", "客服", "官方"));
        keywords.put(KeywordCategory.URGENCY,
            List.of("立即", "馬上", "立刻", "最後期限", "限時", "逾期"));
        keywords.put(KeywordCategory.REWARD,
            List.of("中獎", "獲利", "高額回報", "免費", "優惠", "獎金"));
        keywords.put(KeywordCategory.FEAR,
            List.of("違法", "停用", "凍結", "損失", "被起訴", "帳戶異常"));
        keywords.put(KeywordCategory.ACTION,
            List.of("點擊", "登入", "匯款", "轉帳", "驗證碼", "密碼", "安裝"));
        keywords.put(KeywordCategory.ISOLATION,
            List.of("不要告訴別人", "不要詢問", "不要聯絡官方", "保密"));
        keywords.put(KeywordCategory.VERIFICATION,
            List.of("官方網站", "官方App", "官方 APP", "公開資訊", "可查證"));
        keywords.put(KeywordCategory.LOGIC,
            List.of("所以", "一定", "不然", "否則", "因此"));
    }

    public Map<KeywordCategory, List<String>> all() {
        return Map.copyOf(keywords);
    }
}
