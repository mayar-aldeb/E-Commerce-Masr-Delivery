package org.route.repository;

import org.route.enums.OrderStatus;
import org.route.model.Customer;
import org.route.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepo extends JpaRepository<Order,Integer> {
    @Query("select o.id from Order o where o.orderStatus='READY' order by o.orderPriority ,o.placedAt")
    List<Integer> findReadyOrders();

    List<Order> findAllByCustomer(Customer customer);
}
