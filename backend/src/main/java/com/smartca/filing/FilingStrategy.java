package com.smartca.filing;

/**
 * Implemented once per compliance service (GST, ITR, TDS, …). Each strategy
 * encapsulates the rules for submitting that kind of filing to the relevant
 * government gateway and formatting its acknowledgement.
 *
 * <p>Implementations are discovered by {@link FilingStrategyFactory} via
 * Spring component scanning. Register a new strategy by dropping a
 * {@code @Component} class in the same package — no central switch
 * statement to edit.</p>
 */
public interface FilingStrategy {

    /** Machine code of the service this strategy handles (e.g. "GST_FILING"). */
    String serviceCode();

    /**
     * Returns {@code true} when this strategy handles the given service code.
     * Default matches on {@link #serviceCode()} case-insensitively — override
     * to support aliases.
     */
    default boolean supports(String code) {
        return code != null && code.equalsIgnoreCase(serviceCode());
    }

    /**
     * Perform the filing. Runs synchronously inside the caller's scheduled
     * time budget (the mock pipeline drives this). Must not block for
     * longer than a few seconds in the mock — the real implementation
     * would dispatch to the gateway and poll.
     */
    FilingResult file(FilingRequest request);
}
