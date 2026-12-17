// WalletTest.java  (property: the balance never goes negative, never above MAX)
package edu.itc.canteen.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class WalletTest {

    @Test
    void chargeBeyondBalanceIsRefusedAndChangesNothing() {
        Wallet w = new Wallet(5_000);
        assertThat(w.charge(6_000)).isFalse();
        assertThat(w.balance()).isEqualTo(5_000);
    }

    @Test
    void chargeOfTheWholeBalanceLeavesZero() {
        Wallet w = new Wallet(5_000);
        assertThat(w.charge(5_000)).isTrue();
        assertThat(w.balance()).isZero();
    }

    @Test
    void creditAboveMaxBalanceIsRefusedAndChangesNothing() {
        Wallet w = new Wallet(990_000);
        assertThatThrownBy(() -> w.credit(10_100))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("balance would exceed 1000000");
        assertThat(w.balance()).isEqualTo(990_000);
        w.credit(10_000);
        assertThat(w.balance()).isEqualTo(Wallet.MAX_BALANCE);
    }

    @Test
    void negativeAmountsAreRejected() {
        Wallet w = new Wallet(1_000);
        assertThatThrownBy(() -> w.charge(-100))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> w.credit(0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Wallet(-1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(w.balance()).isEqualTo(1_000);
    }
}