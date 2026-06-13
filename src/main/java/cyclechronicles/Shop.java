package cyclechronicles;

import java.util.*;

/** A small bike shop. */
public class Shop {
  private final Queue<Order> pendingOrders = new LinkedList<>();
  private final Set<Order> completedOrders = new HashSet<>();

  /**
   * Accept a repair order.
   *
   * <p>The order will only be accepted if all conditions are met:
   *
   * <ul>
   *   <li>Gravel bikes cannot be repaired in this shop.
   *   <li>E-bikes cannot be repaired in this shop.
   *   <li>There can be no more than one pending order per customer.
   *   <li>There can be no more than five pending orders at any time.
   * </ul>
   *
   * <p>Implementation note: Accepted orders are added to the end of {@code pendingOrders}.
   *
   * @param o order to be accepted
   * @return {@code true} if all conditions are met and the order has been accepted, {@code false}
   *     otherwise
   */
  public boolean accept(Order o) {
    if (o.getBicycleType() == Type.GRAVEL) return false;
    if (o.getBicycleType() == Type.EBIKE) return false;
    if (pendingOrders.stream().anyMatch(x -> x.getCustomer().equals(o.getCustomer()))) return false;
    if (pendingOrders.size() > 4) return false;

    return pendingOrders.add(o);
  }

  /**
   * Take the oldest pending order and repair this bike.
   *
   * <p>Implementation note: Take the top element from {@code pendingOrders}, "repair" the bicycle
   * and put this order in {@code completedOrders}.
   *
   * @return finished order
   */
  public Optional<Order> repair() {
    // Bonus (task 2.3): take the oldest pending order (FIFO head), "repair" it and move it to the
    // completed orders. If there is nothing to repair, return an empty Optional.
    Order o = pendingOrders.poll();
    if (o == null) return Optional.empty();
    completedOrders.add(o);
    return Optional.of(o);
  }

  /**
   * Deliver a repaired bike to a customer.
   *
   * <p>Implementation note: Find any order in {@code completedOrders} with matching customer and
   * deliver this order. Will remove the order from {@code completedOrders}.
   *
   * @param c search for any completed orders of this customer
   * @return any finished order for given customer, {@code Optional.empty()} if none found
   */
  public Optional<Order> deliver(String c) {
    // Bonus (task 2.3): find any completed order of customer c, remove it from the completed orders
    // and hand it back. If the customer has no completed order, return an empty Optional.
    Optional<Order> found =
        completedOrders.stream().filter(o -> o.getCustomer().equals(c)).findFirst();
    found.ifPresent(completedOrders::remove);
    return found;
  }
}
