package ca.yorku.cssd2101.splitter;

import java.util.List;
import java.util.Map;

/**
 * Defines a strategy for converting member balances into settlement transfers.
 */
public interface SettlementStrategy {

    /**
     * Creates transfers that settle the given member balances.
     *
     * @param balances the member balances to settle
     * @return the transfers needed to settle all balances
     * @throws NullPointerException if balances is null
     * @throws IllegalArgumentException if the balances do not sum to zero
     */
    List<Transfer> settle(Map<Member, Long> balances);
}