package use_case.settle_up;

import entity.Settlement;
import use_case.group_data.GroupFinancialDataAccessInterface;

/**
 * Storage operations needed to suggest and record group payments.
 */
public interface SettleUpDataAccessInterface extends GroupFinancialDataAccessInterface {

    /**
     * Saves the settlement.
     * @param settlement the settlement
     */
    void saveSettlement(Settlement settlement);
}
