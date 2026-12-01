package use_case.settle_up;

import entity.Settlement;
import use_case.view_balances.ViewBalancesDataAccessInterface;

/**
 * Storage operations needed to suggest and record group payments.
 */
public interface SettleUpDataAccessInterface extends ViewBalancesDataAccessInterface {

    void saveSettlement(Settlement settlement);
}
