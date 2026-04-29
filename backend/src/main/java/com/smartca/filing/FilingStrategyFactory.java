package com.smartca.filing;

import com.smartca.filing.strategies.DefaultFilingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Resolves a {@link FilingStrategy} for a given service code.
 *
 * <p>Spring injects every {@link FilingStrategy} bean in the context. The
 * factory walks them in order and returns the first that claims the code;
 * {@link DefaultFilingStrategy} is the last-resort fallback and never
 * leaves callers without a strategy.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FilingStrategyFactory {

    private final List<FilingStrategy> strategies;
    private final DefaultFilingStrategy defaultStrategy;

    public FilingStrategy resolve(String serviceCode) {
        for (FilingStrategy s : strategies) {
            if (s == defaultStrategy) continue; // reserve for fallback
            if (s.supports(serviceCode)) {
                log.debug("Filing strategy {} handles service '{}'",
                        s.getClass().getSimpleName(), serviceCode);
                return s;
            }
        }
        log.debug("No dedicated strategy for service '{}', using default", serviceCode);
        return defaultStrategy;
    }
}
