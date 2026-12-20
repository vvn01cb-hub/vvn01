package com.vvn01.ude.port;

import com.vvn01.ude.quarantine.QuarantineRecord;
import java.util.Optional;

/** Persistence boundary for immutable quarantine snapshots. */
public interface QuarantineRepository {
    void save(QuarantineRecord record);
    Optional<QuarantineRecord> findById(String quarantineId);
}
