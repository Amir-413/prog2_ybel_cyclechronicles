package cyclechronicles;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Shop#accept(Order)} (tasks 2.1 / 2.2).
 *
 * <h2>Why Mockito?</h2>
 *
 * <p>{@link Order} is only a stub so far: {@code getBicycleType()} and {@code getCustomer()} throw
 * {@link UnsupportedOperationException}. The real {@link Shop#accept(Order)} calls exactly those
 * methods, so without test doubles every test would fail with that exception.
 *
 * <p>We therefore <b>mock the collaborator {@code Order}</b> and stub its two getters to return the
 * exact type/customer we need for each equivalence class and boundary value. The <b>system under
 * test — {@code Shop#accept} — is used in its real implementation</b> and is deliberately
 * <i>not</i> mocked. Mocking lets us isolate {@code accept} from the unfinished {@code Order} and
 * drive its inputs precisely; it also keeps the tests fast and independent of any future {@code
 * Order} code.
 *
 * <p>The case numbers refer to {@code LOESUNG_2.1_Aequivalenzklassen.md}.
 */
class ShopAcceptTest {

  private Shop shop;

  @BeforeEach
  void setUp() {
    shop = new Shop(); // real object under test
  }

  /** A mocked {@link Order} with a controlled bicycle type and customer. */
  private static Order order(Type type, String customer) {
    Order o = mock(Order.class);
    when(o.getBicycleType()).thenReturn(type);
    when(o.getCustomer()).thenReturn(customer);
    return o;
  }

  @Nested
  @DisplayName("valid orders are accepted (ÄK1 ∧ ÄK4 ∧ ÄK6)")
  class Accepted {

    @Test
    @DisplayName("TC1: repairable bike into empty shop (size 0)")
    void repairableBikeIntoEmptyShop() {
      assertTrue(shop.accept(order(Type.RACE, "Alice")));
    }

    @Test
    @DisplayName("TC2: every repairable type is accepted (RACE, SINGLE_SPEED, FIXIE)")
    void everyRepairableType() {
      assertTrue(new Shop().accept(order(Type.RACE, "Alice")));
      assertTrue(new Shop().accept(order(Type.SINGLE_SPEED, "Alice")));
      assertTrue(new Shop().accept(order(Type.FIXIE, "Alice")));
    }

    @Test
    @DisplayName("TC6: different customers are accepted while there is room")
    void differentCustomersWhileRoom() {
      assertTrue(shop.accept(order(Type.RACE, "Bob")));
      assertTrue(shop.accept(order(Type.RACE, "Carol")));
      assertTrue(shop.accept(order(Type.RACE, "Alice")));
    }
  }

  @Nested
  @DisplayName("invalid bike types are rejected (ÄK2, ÄK3)")
  class RejectedByType {

    @Test
    @DisplayName("TC3: gravel bikes cannot be repaired")
    void gravelRejected() {
      assertFalse(shop.accept(order(Type.GRAVEL, "Alice")));
    }

    @Test
    @DisplayName("TC4: e-bikes cannot be repaired")
    void ebikeRejected() {
      assertFalse(shop.accept(order(Type.EBIKE, "Alice")));
    }
  }

  @Nested
  @DisplayName("queue constraints are enforced (ÄK5, ÄK7)")
  class RejectedByQueue {

    @Test
    @DisplayName("TC5: a second pending order for the same customer is rejected (ÄK5)")
    void duplicateCustomerRejected() {
      assertTrue(shop.accept(order(Type.RACE, "Alice"))); // first order accepted
      assertFalse(shop.accept(order(Type.RACE, "Alice"))); // same customer -> rejected
    }

    @Test
    @DisplayName("TC7 + TC8: boundary of the five-order limit (size 4 accepts, size 5 rejects)")
    void queueSizeBoundary() {
      // Fill with five distinct-customer, repairable orders. Each is accepted because the size
      // *before* adding is 0..4 (all <= 4). The fifth accept is the boundary case TC7 (size 4).
      String[] customers = {"c1", "c2", "c3", "c4", "c5"};
      for (int i = 0; i < customers.length; i++) {
        assertTrue(
            shop.accept(order(Type.RACE, customers[i])),
            "order #" + (i + 1) + " should still fit (size before = " + i + ")");
      }

      // Now five orders are pending (the maximum). A sixth (distinct customer, repairable) is
      // rejected because size before = 5 > 4. This is boundary case TC8.
      assertFalse(shop.accept(order(Type.RACE, "c6")), "6th pending order must be rejected");
    }

    @Test
    @DisplayName("TC9: if several reject reasons apply, the order is still rejected")
    void multipleReasonsStillRejected() {
      for (String c : new String[] {"c1", "c2", "c3", "c4", "c5"}) {
        assertTrue(shop.accept(order(Type.RACE, c)));
      }
      // Gravel AND full queue: the type check fires first, result is false either way.
      assertFalse(shop.accept(order(Type.GRAVEL, "c6")));
    }
  }

  @Test
  @DisplayName("accept really queries the mocked order (interaction check)")
  void acceptInteractsWithOrder() {
    shop.accept(order(Type.RACE, "Bob")); // one pending order with a different customer
    Order o = order(Type.RACE, "Alice");
    shop.accept(o);
    // accept checks the type twice (GRAVEL and EBIKE guards) and compares the customer once
    // against the single pending order.
    verify(o, times(2)).getBicycleType();
    verify(o, times(1)).getCustomer();
  }
}
