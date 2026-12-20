# PDS 原始資料來源回收與缺口登錄 V1.0

- 文件 ID：PDS-SOURCE-RECOVERY-GAPS-001
- 狀態：SOURCE INVENTORY VERIFIED / RECOVERY IN PROGRESS
- 日期：2026-12-20
- 來源追溯：[全系統架構確認與原始資料追溯](../architecture/PDS_ARCHITECTURE_CONFIRMATION_SOURCE_TRACE_V1.0.md)
- 歷史封存：[VVN01 歷史原始封存檔與來源追溯登錄](VVN01_ARCHIVE_PROVENANCE_REGISTER_V1.0.md)

## 1. 已找到的來源

| 來源 | 位置／版本 | 可證實內容 | 限制 |
|---|---|---|---|
| VVN01 原始分支 | GitHub recovery/v4.5-evidence-first @ 2ba9f4b29038d030901d3b821caa9a568f501033 | 58 main Java、10 test Java、Maven/Gradle、Docker、DB migrations | 不是已證實的 V4.5.3 原始 ZIP 位元還原 |
| VVN01 remediation | GitHub work/pds-vvn01-parallel-remediation-2026-12-20 | 修正文件、測試、架構與服務手冊 | 與原始分支隔離，未合併 |
| VVN01 歷史封存清冊 | Library archive_inventory.csv | 39 個 ZIP 名稱、大小、SHA-256、entry count、testzip | 目前未找到每個 ZIP 的 raw bytes |
| VVN01 文字來源匯出 | Library TEXT_SOURCE_EXPORT.md | 3,367,376 bytes、SHA-256、2,255 個 source sections、涵蓋 39 個 archive names | 抽取文字不是原始 ZIP；未保證包含所有 binary entries |
| V4.5 benchmark archive metadata | scam-truth-java-v4.5-evidence-first-benchmark.zip | 633,736 bytes、SHA-256 4541d95411fef5e327604336cd11fc6cecf99ce44db5d145e4584a9ad190c756、164 entries、testzip OK | 文字匯出中可見 57 main Java／8 test Java，與 GitHub 原始分支 58／10 不一致 |
| PDS Universal-Plus architecture | prior user-approved PDS 1.0 decisions + current GitHub PDS core catalog | 16 modules、package baseline、read-only、Universal-Plus、PDS→UDE→VVN01 | 本次分支未找到 PDS Java source tree |
| NIRA contracts / blueprint | GitHub main @ e3fee62040b73c32a0072358c569922f9af5acef | Intent decomposition、capability matching、authority precheck、execution state contracts | remediation branch 未找到 NIRA Java implementation |
| UDE original branch | GitHub ude/core-domain-v1.0 @ 6afc0c2d6ab2b7e00f5e93c70ff28e3fc618febe | UDE original source baseline | 同 repository different branch；not independent repository |
| UDE remediation | GitHub work/pds-ude-parallel-remediation-2026-12-20 @ 1722cd1a8c9ab7cf292c0d246185bb9cb0486672 | Java17 core、JSON adapter、ports、plans、manual、CI | production adapters incomplete |

## 2. 未找到或尚未證實的來源

1. 獨立 PDS 原始 repository 或完整 Java source archive。
2. 候選檔 alpine-sapher-v4.5.3-dependency-neutral-2026-12-20.zip 的 raw bytes 與 SHA-256；它不在目前可見 39 筆 inventory。
3. VVN01 V4.5 benchmark ZIP 的 raw bytes；目前只有 inventory metadata 與 extracted text export。
4. NIRA Java source archive／可執行實作。
5. 腳本藝術學院完整歷史部門、服務契約、原始設計文件。
6. Guardian、DESTROYER、Maintenance、Recovery、Sentinel、Guardian Hound、SOE、SEB、Instructor AI、SLO、NOD、IRRS 等獨立系統的原始程式與逐項職責文件。
7. UKRD schema、database、connector、refresh worker 與 source license/authorization records。
8. CIAPS、SLS 等專項域的原始資料模型、服務契約與測試資料。

## 3. 回收與比對方法

- 原始 ZIP：取得 raw bytes → SHA-256 → archive integrity → safe extraction → per-file manifest → compare Git branches → classify differences。
- 歷史對話／使用者決策：標記 USER_CONFIRMED / PRIOR_DECISION / ASSISTANT_PROPOSAL / NEEDS_CONFIRMATION。
- GitHub 文件：記錄 repository、branch、commit、path、blob SHA 與版本。
- 程式碼：記錄 class/interface、public signatures、dependencies、call graph、tests。
- 測試：記錄 source commit、workflow run、job、result、artifacts 與 reviewer。
- 不一致：建立 conflict item，不自動選擇、不覆寫來源。

## 4. 不可採取的捷徑

- 不以歷史摘要替代 raw source。
- 不把 V4.5 benchmark ZIP 認定為 V4.5.3。
- 不把 PDS architecture catalogue 當成 PDS Java source 已完成。
- 不把 NIRA contract/blueprint 當成 NIRA runtime。
- 不把同一 GitHub repository 的不同分支稱為獨立 repository。
- 不刪除未完成系統的需求登錄。

## 5. 修訂紀錄

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 建立 VVN01 archive inventory、PDS/NIRA/UDE source gaps 與回收比對方法 | SOURCE INVENTORY VERIFIED |
