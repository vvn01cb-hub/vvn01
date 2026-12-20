# NIRA 意圖辨識與協作規劃設計／操作指南 V1.0

- 文件 ID：PDS-NIRA-OPS-001
- 狀態：DESIGN-ONLY / IMPLEMENTATION PENDING
- 原始來源（GitHub main）：NIRA_ENGINE_CONTRACTS_V1.0.md、NIRA_JAVA_IMPLEMENTATION_BLUEPRINT_V1.0.md
- remediation branch：work/pds-vvn01-parallel-remediation-2026-12-20
- 注意：本分支未找到 NIRA Java 執行碼；以下不是可執行服務手冊。

## 1. 系統定位

NIRA 是自然語言意圖理解、任務拆解、能力探索、引擎匹配、協作規劃、執行狀態追蹤及結果彙整協調層。使用者不需要知道內部引擎名稱。

NIRA 不是專業判斷引擎、權限簽發者或最高治理者；匹配成功不代表已授權，任務規劃不代表已執行，開始執行不代表完成。

## 2. 登錄的能力

- IntentUnderstandingEngine
- ContextAnalysisEngine
- RequirementDecompositionEngine
- EngineCapabilityRegistry
- EngineMatchingEngine
- CollaborationPlanner
- AuthorityPrecheckEngine
- ExecutionStateMonitor
- UnifiedResponseEngine
- UnfulfilledRequirementDetector
- EDR 保留為 registry／descriptor discovery 功能，不另列為使用者直接呼叫的獨立引擎。

## 3. 預定工作流程

RECEIVED → UNDERSTOOD → DECOMPOSED → MATCHED → SELF_ASSESSED → AUTHORIZED → READY → RUNNING → COMPLETED。

其他狀態包括 BLOCKED、PARTIAL、FAILED、QUARANTINED、CANCELLED。每次狀態轉換都必須有來源事件與身份；未授權不得進入 RUNNING；沒有輸出引用與完整性證據不得標示 COMPLETED。

## 4. 使用者操作原則（設計要求）

1. 使用者以自然語言描述目標，不必指定引擎名稱。
2. NIRA 保留原始請求，另存解析結果、假設與歧義。
3. 複合請求拆成單一目標、輸入、輸出及依賴明確的任務。
4. 若歧義會實質改變執行結果，提出一個聚焦澄清。
5. 顯示匹配引擎、專業責任、限制、所需資料、狀態及未完成事項。
6. 未授權、無法驗證、依賴失效或高風險時，保持 BLOCKED 或轉人工核准。
7. 不得把 AI 生成的核准聲明當成人類核准。

## 5. 權限與安全

- EngineDescriptor 是能力宣告，不是執行證明。
- EngineMatch score 只用於候選排序，不是授權、真實性或品質證明。
- AuthorityDecision 必須由指定政策服務依主體、任務、目的、範圍、期限及資料分類決定。
- 高影響、不可逆、對外或法律重大操作須有可驗證人類核准及職責分離。
- execution event 只能由已驗證的執行服務代表自身發出。
- 任務未完成、部分完成或失敗必須如實回報。

## 6. 維修／實作整合規則

目前 NIRA Java blueprint 僅是設計規格，套件名稱及介面簽章皆須在取得並檢查實際 source archive 後定稿。不得直接照 blueprint 新建重複類別或覆蓋現有 VVN01 entry point。

未來實作前置：確認 repository/source archive、既有 base package、依賴、契約版本、identity/approval provider、audit port、測試資料及隔離環境。

## 7. 驗收測試

自然語言同義請求、複合任務拆解、引擎自評、越權匹配阻擋、缺輸入、policy outage fail-closed、AI 偽造人類核准、schema major version mismatch、duplicate idempotency、partial output、錯誤狀態轉換、audit provenance、DESTROYER 最小範圍隔離。

## 8. 狀態

- Requirement：APPROVED（架構登錄）
- Implementation：本次 remediation branch NOT_FOUND
- Verification：NOT_TESTED
- Deployment：NOT_DEPLOYED
- Runtime：UNKNOWN

## 9. 修訂紀錄

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 依 main 分支 NIRA contracts 與 Java blueprint 建立設計指南 | DESIGN-ONLY |
