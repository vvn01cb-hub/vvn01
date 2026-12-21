# 🦞 Evidence-First Benchmark — V4.4 → V4.5

## 目的
用同一組固定、人工標註的 20 個中文案例，比較舊版「關鍵字式 action request」與 V4.5 `FactExtractionEngine.hasAssertedActionRequest()` 的差異。

> 重要：這份結果是 **Evidence-First 元件層級量化**，不是整個 Judge 的 accuracy 宣稱。完整 Risk/Judge 前後對照需在具備 Gradle/Maven 依賴的環境執行完整 pipeline benchmark。

## Dataset
- 20 cases
- SCAM：8
- BENIGN：6
- AMBIGUOUS：6
- Gold label：是否存在「已明確提出/描述的操作要求」

## 結果

| Metric | Legacy | V4.5 Evidence-First | Change |
|---|---:|---:|---:|
| Accuracy | 65.0% | **80.0%** | **+15.0 pp** |
| Precision | 55.6% | **83.3%** | **+27.8 pp** |
| Recall | 62.5% | 62.5% | 0.0 pp |
| F1 | 58.8% | **71.4%** | **+12.6 pp** |
| False-positive rate | 33.3% | **8.3%** | **-25.0 pp** |
| TP | 5 | 5 | 0 |
| FP | 4 | **1** | **-3** |
| FN | 3 | 3 | 0 |
| TN | 8 | **11** | **+3** |

### 最有價值的改善
舊版誤報：`B11, B16, B17, B20`。

V4.5 修正：`B11, B16, B20`。

仍未修正：`B17`。

`B17` 是重要的下一個測試：
> 「我看到有人說中獎要先付款，我只是轉述這句話，沒有收到任何通知。」

目前 Fact Extraction 仍可能把「轉述內容」裡的 `付款` 當成使用者正在提出操作要求。

## 目前暴露出的 Recall 缺口
V4.5 與 Legacy 都漏掉：`B03, B05, B07`。

原因不是 Evidence-First 的否定處理，而是動作詞彙/語意覆蓋不足，例如：
- 「轉到」沒有直接命中 `轉帳`
- 「把錢匯到」沒有直接命中 `匯款`
- 「下載遠端控制程式」目前不在 action vocabulary

因此下一步應該是 **Action Ontology + 語意同義詞 + speaker/quotation scope**，而不是單純再加關鍵字。

## 執行方式
完整專案 benchmark 應在具備 Gradle Wrapper JAR 或系統 Gradle 的環境執行。此次執行環境的 `gradlew` 明確提示未包含 Wrapper JAR，因此沒有把未執行的完整 Java pipeline 測試冒充成已通過。

本次已用 V4.5 `FactExtractionEngine` 的實際 Java 類別做獨立編譯/執行，取得上述元件級結果。
