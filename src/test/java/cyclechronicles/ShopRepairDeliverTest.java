package cyclechronicles;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Bonus (task 2.3): tests for {@link Shop#repair()} and {@link Shop#deliver(String)}.
 *
 * <p>Both methods were unimplemented (they threw {@link UnsupportedOperationException}). Based on
 * their Javadoc we assume the following behaviour and implement + test it accordingly:
 *
 * <ul>
 *   <li><b>repair()</b>: takes the <i>oldest</i> pending order (FIFO), marks it completed and
 *       returns it; returns {@link Optional#empty()} if there is nothing to repair.
 *   <li><b>deliver(c)</b>: returns and removes <i>any completed</i> order of customer {@code c};
 *       returns {@link Optional#empty()} if the customer has no completed order. A merely pending
 *       (not yet repaired) order is <i>not</i> delivered.
 * </ul>
 *
 * <p>As in task 2.2, {@link Order} is mocked (it is still only a stub) while the real {@link Shop}
 * is exercised. Mockito lets us put orders with defined customers into the shop and check that the
 * FIFO/lookup logic behaves as assumed.
 */
class ShopRepairDeliverTest {

  private static Order order(Type type, String customer) {
    Order o = mock(Order.class);
    when(o.getBicycleType()).thenReturn(type);
    when(o.getCustomer()).thenReturn(customer);
    return o;
  }

  @Nested
  @DisplayName("repair()")
  class Repair {

    @Test
    @DisplayName("returns empty when there is nothing to repair")
    void emptyShop() {
      assertTrue(new Shop().repair().isEmpty());
    }

    @Test
    @DisplayName("returns the previously accepted order")
    void returnsAcceptedOrder() {
      Shop shop = new Shop();
      Order o = order(Type.RACE, "Alice");
      shop.accept(o);

      assertSame(o, shop.repair().orElseThrow());
    }

    @Test
    @DisplayName("repairs the oldest pending order first (FIFO)")
    void fifoOrder() {
      Shop shop = new Shop();
      Order first = order(Type.RACE, "Alice");
      Order second = order(Type.RACE, "Bob");
      shop.accept(first);
      shop.accept(second);

      assertSame(first, shop.repair().orElseThrow());
      assertSame(second, shop.repair().orElseThrow());
      assertTrue(shop.repair().isEmpty()); // nothing left
    }
  }

  @Nested
  @DisplayName("deliver(customer)")
  class Deliver {

    @Test
    @DisplayName("returns empty for an unknown customer")
    void unknownCustomer() {
      assertTrue(new Shop().deliver("Nobody").isEmpty());
    }

    @Test
    @DisplayName("does not deliver an order that is only pending (not yet repaired)")
    void pendingIsNotDelivered() {
      Shop shop = new Shop();
      shop.accept(order(Type.RACE, "Alice")); // accepted but not repaired

      assertTrue(shop.deliver("Alice").isEmpty());
    }

    @Test
    @DisplayName("delivers a repaired order and removes it (second delivery is empty)")
    void deliversAndRemoves() {
      Shop shop = new Shop();
      Order o = order(Type.RACE, "Alice");
      shop.accept(o);
      shop.repair();

      assertSame(o, shop.deliver("Alice").orElseThrow());
      assertTrue(shop.deliver("Alice").isEmpty()); // already delivered
    }

    @Test
    @DisplayName("delivers the order belonging to the requested customer")
    void picksMatchingCustomer() {
      Shop shop = new Shop();
      Order alice = order(Type.RACE, "Alice");
      Order bob = order(Type.RACE, "Bob");
      shop.accept(alice);
      shop.accept(bob);
      shop.repair(); // Alice completed
      shop.repair(); // Bob completed

      assertSame(bob, shop.deliver("Bob").orElseThrow());
      assertSame(alice, shop.deliver("Alice").orElseThrow());
    }
  }
}
