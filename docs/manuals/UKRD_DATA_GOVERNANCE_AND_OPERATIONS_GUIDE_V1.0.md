# UKRD 多功能知識與參考資料庫治理／操作指南 V1.0

- 文件 ID：PDS-UKRD-OPS-001
- 狀態：ARCHITECTURE-ONLY / DATABASE AND CONNECTORS NOT IMPLEMENTED
- 來源：PDS Unified System & Engine Register V1.2 §8A
- 分支：work/pds-vvn01-parallel-remediation-2026-12-20

## 1. 系統定位

UKRD 是獨立資料域，管理官方網站／網域／服務入口、公開電話與聯絡管道、商家與分店資料、官方 App／服務參照、來源觀測、驗證歷史、更新與爭議更正。它不是 VVN01 案件／證據 repository。

## 2. 資料分類

- 官方機構、法人、品牌、商家、分店及營運者實體。
- 官方網域、子網域、網站、登入／付款／公告頁及服務入口。
- 公開電話、客服管道、公開電子郵件及服務時間。
- 官方 App、數位服務、公開登記與主管機關參照。
- 來源觀測、驗證狀態、更新事件、爭議、更正及存取稽核。

不得收集無關私人個資、個人住址／私人電話、密碼、OTP、支付秘密或不必要敏感資料。

## 3. 信任狀態生命週期

DISCOVERED → SOURCE_IDENTIFIED → FORMAT_VALIDATED → CORROBORATED → HUMAN_OR_POLICY_APPROVED → ACTIVE。

其他狀態：UNVERIFIED、CONFLICTED、STALE、EXPIRED、REVOKED、SUSPICIOUS、QUARANTINED、REJECTED。

搜尋結果、HTTPS lock、來電顯示、商家目錄、使用者聲稱或網址字串本身，都不能單獨證明官方身分。

## 4. 來源核實原則

優先使用機構／法人自身官方發布、主管機關／政府登記、可信營運者管道與權威公開登記。重要電話或網域變更須由獨立權威來源交叉核實；不得回撥可疑訊息內提供的電話作為唯一驗證。

法人、品牌、加盟店、商家帳戶、付款收款方、網站營運者與電話訂戶必須分開建模，不可只因名稱相似就合併。

## 5. 更新與維護流程（設計要求）

- 以官方變更 feed、簽署公告、監管發布、API/webhook 等來源事件更新。
- 依來源類別安排週期性 freshness review。
- 保留不可覆寫的原始 observation，另記更正及版本。
- 緊急撤銷與 stale monitor 不得因更新失敗而延長有效期。
- 每次 refresh 記錄來源、時間、方法、結果、digest、reviewer 及失敗原因。
- 不承諾即時全球完整或永久準確；更新 SLA 須在來源授權、rate limit 與連線可用性確定後制定。

## 6. 邏輯資料模型（尚未建立實體 schema）

reference_entities、reference_aliases、official_domains、official_urls、public_phone_numbers、businesses、merchant_branches、official_apps、source_registry、source_observations、field_verifications、change_events、refresh_jobs、refresh_runs、entity_relationships、disputes_and_corrections、access_audit。

以上是邏輯模型清單，不是已建立的資料庫表。

## 7. 使用與整合邊界

VVN01 可將 UKRD 資料作為來源線索與查證方向；不得因 UKRD 中有一筆 URL 或電話就自動標記為已驗證證據或直接形成判斷。UDE 提供版本化、目的限定的讀取／交換契約；Guardian/CIDS 保護 connector 與存取。

## 8. 安全與驗收

測試應涵蓋 source provenance、official-source corroboration、錯誤合併、品牌／法人分離、電話／網域變更、stale/revoked 狀態、refresh outage、重複事件、資料更正、存取權限、tenant isolation、audit integrity、retention/deletion。

## 9. 現況

- Requirement：APPROVED
- Architecture：REGISTERED
- Implementation：本次 branch 未找到 database/schema/connectors/refresh workers
- Verification：NOT_TESTED
- Deployment：NOT_DEPLOYED
- Runtime：UNKNOWN

## 10. 修訂紀錄

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 依 UKRD 架構登錄 §8A 建立資料治理與操作指南 | ARCHITECTURE-ONLY |
