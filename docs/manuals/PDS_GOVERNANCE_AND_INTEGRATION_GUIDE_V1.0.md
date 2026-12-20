# PDS 治理與整合操作指南 V1.0

- 文件 ID：PDS-GOV-OPS-001
- 狀態：ARCHITECTURE-VERIFIED GUIDE / IMPLEMENTATION NOT VERIFIED
- 來源：PDS Ecosystem Integration Blueprint V1.3、PDS Unified System & Engine Register V1.2、TECGC V1.0.1
- 分支：work/pds-vvn01-parallel-remediation-2026-12-20

## 1. 系統定位

PDS 是全生態系統的治理、登錄、資料來源追溯、能力目錄、依賴關係、契約治理、整合規劃及驗收協調核心。PDS 不是所有系統的超級管理員、不是每個資料庫的所有者，也不是 VVN01 專業判斷的最終裁決者。

## 2. 主要責任

- 維護系統／引擎唯一 ID、名稱、責任、狀態、版本、owner、reviewer 與來源證據。
- 維護系統依賴圖、契約版本、資料分類、權限邊界與整合驗收紀錄。
- 區分需求、實作、驗證、部署、runtime 五種狀態。
- 保留歷史版本、異議、來源 provenance、修訂與回復紀錄。
- 只協調有授權的整合，不自行取得其他系統的管理權。

## 3. 系統操作流程（治理層）

1. 收到整合需求後建立可追溯需求項目。
2. 從原始 Project Data、GitHub branch、commit、原始碼、契約與測試證據盤點。
3. 確認系統 owner、資料範圍、身份授權、輸入輸出契約及依賴。
4. 將架構決策與實作任務分開登錄。
5. 先做本地 contract tests，再做 adapter integration，最後才評估 sandbox external integration。
6. 由非實作者進行獨立驗收。
7. 只有在必要核准、測試、回復計畫與部署授權均具備後，才提出發布建議。

## 4. 權限邊界

PDS 不得：
- 覆蓋 specialist system 的專業結論；
- 代替 Guardian 執行安全治理；
- 代替人類核准高影響或不可逆操作；
- 自行變更五證、三鏡、Confidence、Risk、Routing、JudgeEngine 的核心判斷政策；
- 把架構登錄誤報為程式實作或 runtime 健康；
- 自行建立外部帳號、付費服務、資料庫或正式部署。

## 5. 維護與故障處理

若 registry、dependency graph 或整合狀態不一致：
- 保留原始來源及各分支版本；
- 標記衝突與來源，不自動覆蓋；
- 對受影響整合標記 BLOCKED；
- 只修復登錄／契約中經確認的差異；
- 由獨立 QA 核對引用 commit、檔案內容及測試證據；
- 恢復整合前確認各系統 owner 同意、版本相容及 rollback 可用。

## 6. 實作狀態

本次檢查的 remediation branch 有治理登錄、整合藍圖、文件索引與測試計畫文件；未找到可證實的完整 PDS 執行服務、資料庫、registry API、依賴圖 runtime 或整合 acceptance ledger service。此文件是治理操作指南，不是可執行系統操作手冊。

## 7. 驗收要求

registry schema validation、duplicate ID、stale descriptor、dependency cycle、contract incompatibility、unauthorized amendment、provenance mismatch、version rollback、missing evidence、independent approval 與 audit continuity tests。

## 8. 修訂紀錄

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 依 PDS 架構藍圖及總登錄表建立治理操作指南 | ARCHITECTURE-VERIFIED |
