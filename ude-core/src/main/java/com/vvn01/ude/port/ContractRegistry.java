package com.vvn01.ude.port;

import com.vvn01.ude.contract.ContractVersion;

/** Read-only lookup port for registered exchange contract versions. */
public interface ContractRegistry {
    boolean supports(String contractId, ContractVersion version);
}
