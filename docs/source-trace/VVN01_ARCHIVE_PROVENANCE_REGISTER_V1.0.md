# VVN01 歷史原始封存檔與來源追溯登錄 V1.0

- 文件 ID：VVN01-ARCHIVE-PROVENANCE-001
- 版本：1.0.0
- 狀態：LIBRARY INVENTORY VERIFIED / RAW ZIP BYTES NOT PRESENT IN CURRENT LIBRARY SEARCH
- 來源檔案：archive_inventory.csv
- Inventory SHA-256：7a903921b491735bcee86a80c08f664e33c46743acf3db76c215f7d819eb9f89
- Extracted source export：TEXT_SOURCE_EXPORT.md
- Source export size：3,367,376 bytes
- Source export SHA-256：9a604216f6e2f1fd68dcb613409ffb180c1cf8f8d4e8ec248508c0ff3143a54d
- Source export records：2,255 source-file sections from 39 archive names
- 原始檔案目前保存在 ChatGPT Library；本次未找到 39 個原始 ZIP 的獨立 raw bytes，不得宣稱已將 ZIP 原件重新上傳 GitHub。

## 1. 關鍵來源差異

- GitHub VVN01 原始分支 recovery/v4.5-evidence-first，基線 commit 2ba9f4b29038d030901d3b821caa9a568f501033：58 個 src/main/java Java 檔、10 個 src/test/java 測試檔。
- Library archive inventory 中的 scam-truth-java-v4.5-evidence-first-benchmark.zip：633,736 bytes、SHA-256 4541d95411fef5e327604336cd11fc6cecf99ce44db5d145e4584a9ad190c756、164 archive entries、testzip=OK。
- TEXT_SOURCE_EXPORT 對該 V4.5 benchmark archive 可見 93 個文字來源檔案區段，其中 57 個 main Java 檔、8 個 test Java 檔。
- 因 GitHub 原始分支與 V4.5 benchmark archive 的 Java／測試數量不一致，不能直接宣稱兩者位元完全一致或互為唯一 canonical archive。需要取得原始 ZIP bytes 後做逐檔 SHA-256、路徑與內容比對。
- 候選檔名 alpine-sapher-v4.5.3-dependency-neutral-2026-12-20.zip 不在目前可見的 39 筆 inventory 中；不得當作已驗證原始檔。

## 2. Archive inventory（39 筆）

| # | Archive | Size bytes | SHA-256 | Entries | testzip |
|---:|---|---:|---|---:|---|
| 1 | scam-truth-java-mvp-v2.zip | 12505 | 09d2e848ab706b4c14158c88dfb4b9cfe3c2e791f9c5c11080cf62fd721637bf | 21 | OK |
| 2 | scam-truth-java-mvp-v3-keyword-optimized.zip | 16420 | 7edb5558e6c9d2851597b5f1aec9a7842e60b5d8bfbab2da2666ee4d455cc9c8 | 27 | OK |
| 3 | scam-truth-java-mvp-v4-next.zip | 22811 | 4742f350458a71e8a1a36006ce8925866219172580ffa71d626376b06ea32e9e | 50 | OK |
| 4 | scam-truth-java-mvp-v4.zip | 24027 | c6726085c78301ae964e628ce84ecffb238c6db874a4eb04f3631682471a6a0e | 51 | OK |
| 5 | scam-truth-java-mvp.zip | 12042 | 2fbe5bf4aa670ef279e3c988c3684408b42453ede63d5b6ab2a0addb49d597a5 | 20 | OK |
| 6 | scam-truth-java-v4-2(1).zip | 131508 | a30d216501b8dd476a8a26bfa024bb3bde91f3edc20df32bb1ffdbec746a4ec1 | 242 | OK |
| 7 | scam-truth-java-v4-2(2).zip | 131508 | a30d216501b8dd476a8a26bfa024bb3bde91f3edc20df32bb1ffdbec746a4ec1 | 242 | OK |
| 8 | scam-truth-java-v4-2.zip | 131508 | a30d216501b8dd476a8a26bfa024bb3bde91f3edc20df32bb1ffdbec746a4ec1 | 242 | OK |
| 9 | scam-truth-java-v4.1-hardened.zip | 25219 | 3ee6e5de6d25f1d70dedd2c0f5aefb69c45b08c72051ce1c723136b9b07158e9 | 53 | OK |
| 10 | scam-truth-java-v4.1.1-caseid.zip | 25478 | f60272f53fa9ea3e7c6770d5b43d69a5365a85d6d062f3a20b3999af90b06c09 | 53 | OK |
| 11 | scam-truth-java-v4.1.1-mvp-deploy.zip | 30061 | b20fedf192fea2adbce190af3536bcd1128208908a958122ae2618005ac3dc1a | 62 | OK |
| 12 | scam-truth-java-v4.1.6-mvp-final.zip | 33006 | 5dfe41b859d45dd0a31a026e8b6081942390a918ae5bad1cc826f5864791b00e | 66 | OK |
| 13 | scam-truth-java-v4.2-final.zip | 40235 | ffc03920cc27e11966c4a0a9778445d6566d998c953de0882c1bf962629deabc | 85 | OK |
| 14 | scam-truth-java-v4.2.1-docker-ready.zip | 41107 | 4a470b7d7337ffb5ad143648b474ec51da4a97e76bd6dd3df807d8bd5f30a778 | 87 | OK |
| 15 | scam-truth-java-v4.2.1-final.zip | 40867 | aae389c189142b05b8039410145b71f919d54c90ed18c5d398c4a0ac198cc85a | 86 | OK |
| 16 | scam-truth-java-v4.2.1-mac-upload.zip | 41548 | 19b1debaee6338e46a70f609d951eabaa2a947a32089720eacb40f9d8eb55c9c | 87 | OK |
| 17 | scam-truth-java-v4.2.1-mac-upload_2.zip | 41548 | 19b1debaee6338e46a70f609d951eabaa2a947a32089720eacb40f9d8eb55c9c | 87 | OK |
| 18 | scam-truth-java-v4.3-cargo-learning-diff.zip | 65509 | 3c372515de0bececc0e23bf6cc8d6943fb290bb3f0ed2bea05f7dc51502dd074 | 114 | OK |
| 19 | scam-truth-java-v4.3-cargo-learning.zip | 63877 | 92db10394c5681a35a37fbb993d3f9d40d7836baecb6dcbf8197b306012ed534 | 114 | OK |
| 20 | scam-truth-java-v4.3-core-optimized.zip | 66250 | 406e4adc8f805c90f1ffd693b2985ab6efc3a842505a4269d571289a8eb3faec | 114 | OK |
| 21 | scam-truth-java-v4.3.1-auto-fixed.zip | 75893 | fc4bedf4a24586a166b3068d3690aea1d7cbb5f21f039b2ae89f10ce1b1c52f7 | 119 | OK |
| 22 | scam-truth-java-v4.3.1-cargo-robot-final.zip | 72576 | 04d3bbeb18f963eaff09780011998a168b5edbede9e695f609cd4b994ee7d0a0 | 116 | OK |
| 23 | scam-truth-java-v4.3.1-cargo-robot-maven-dual-fixed.zip | 75417 | e236faaf28e3888b8270d11acbcebfc952b8b078603f3310be6966f88dbe78a3 | 119 | OK |
| 24 | scam-truth-java-v4.3.1-cargo-robot-maven-dual.zip | 75427 | 10c282cb83b94fa5cf87362d712c0b0b53dc0ff468ff13330be7e7357d47751a | 119 | OK |
| 25 | scam-truth-java-v4.3.1-cargo-robot-upgrade.zip | 69363 | 9d6b9aafb69da40951a0d5c60115589aa223281df06ef4e28d5e77f9d9c721f6 | 115 | OK |
| 26 | scam-truth-java-v4.3.1-context-fix.zip | 75893 | a74be388b387eb2d22f2358c7b1eaa5a0c294925fd39cb4952125f4d54f9e26b | 119 | OK |
| 27 | scam-truth-java-v4.3.1-h2-flyway-fix.zip | 73677 | 51184fa8d4d077ffd3f579dd0c0b3f568ddc2d6018118f72924cd0b96817e8b8 | 120 | OK |
| 28 | scam-truth-java-v4.3.1-maven-test-fixed-v2.zip | 64559 | e4bc32eac1d10a87b1a08da963dd9f0fbfa44bae2f69cc5a0ea11f12610501cb | 74 | OK |
| 29 | scam-truth-java-v4.3.1-test-fixed.zip | 61451 | 27ccd164d94d4ae35406cf5f79f3c206eaca9a5b8dac61b334462d4662c48048 | 74 | OK |
| 30 | scam-truth-java-v4.4-cargo-ai-fraud.zip | 85239 | 52c9abcbe77f021c43c82142a518849a87f2394d314a894a6bc5daf774c4237c | 134 | OK |
| 31 | scam-truth-java-v4.4-cargo-ai-gateway-test.zip | 80088 | ddbfd1886ef41dbb73480e55dc63b34215454230aafe8b0b2315063d41ef7613 | 133 | OK |
| 32 | scam-truth-java-v4.4-evidence-first.zip | 95685 | 1a7d22ee3b89b91124389115ed66432eafece04269ae5685a94dce108486181d | 154 | OK |
| 33 | scam-truth-java-v4.4-integrated-baseline.zip | 84337 | 2817c725a9a229a260aeff9a9ae718e9006a3b497d3e6f21135bba79f58fd0c0 | 140 | OK |
| 34 | scam-truth-java-v4.4-postgres-ledger.zip | 264719 | 0902f77f108aa19833c13cf5377132c373370cbb15a4a275d921ab8b68c6a299 | 153 | OK |
| 35 | scam-truth-java-v4.4-unified-event-ledger.zip | 87691 | 272157e91473f51d0bc4ca711c3c41460020e6dc216af83b619533a012ce550c | 145 | OK |
| 36 | scam-truth-java-v4.5-evidence-first-benchmark.zip | 633736 | 4541d95411fef5e327604336cd11fc6cecf99ce44db5d145e4584a9ad190c756 | 164 | OK |
| 37 | scam-truth-v4.4-canonical-baseline.zip | 84059 | 4b3bdfe214b272e199c8dba94f31c3ca58c815f0e5899ce2000fc48b7fbe0654 | 136 | OK |
| 38 | v43final-2(1).zip | 125309 | fd7448e0b10ebd3ad0517c3df88e07db41e3539471d94cb80493967022e05098 | 238 | OK |
| 39 | v43final-2.zip | 125309 | fd7448e0b10ebd3ad0517c3df88e07db41e3539471d94cb80493967022e05098 | 238 | OK |

## 3. Source export coverage

TEXT_SOURCE_EXPORT.md contains 2,255 source-file sections covering the same 39 archive names. The V4.5 benchmark archive has 93 text source sections in the export, including 57 main Java files and 8 test Java files. The source export is extracted text, not a raw ZIP replacement and not proof that all 164 archive entries were text-extracted.

## 4. Reconciliation procedure

1. Obtain the original raw ZIP file for each archive that must be promoted as canonical.
2. Verify SHA-256 against this inventory before extraction.
3. Record archive entries, paths, duplicate paths, symlinks, binary assets, file sizes and zip integrity.
4. Extract into a quarantine/work directory without overwriting current source.
5. Generate per-file SHA-256 manifest and compare against GitHub original branch and current remediation branch.
6. Classify each difference as missing, added, modified, deleted, renamed, generated, or environment-specific.
7. Preserve every historical version; only propose a canonical baseline after creator approval and independent review.

## 5. Important exclusions

- Do not assume same SHA across duplicate filenames means separate independent versions; rows 6–8, 16–17 and 38–39 share hashes.
- Do not use the V4.5 benchmark ZIP as a substitute for a missing V4.5.3 ZIP.
- Do not silently promote extracted text into a new executable source tree.
- Do not merge historical ZIPs into the current remediation branch without file-level provenance and review.

## 6. 修訂紀錄

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 將 Library archive_inventory.csv 的 39 筆歷史 ZIP、SHA-256、entry count、testzip 與 TEXT_SOURCE_EXPORT 覆蓋範圍登錄 GitHub | LIBRARY INVENTORY VERIFIED |
