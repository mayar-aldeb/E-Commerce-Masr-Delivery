package org.route.repository;

import org.route.enums.OrderStatus;
import org.route.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepo extends JpaRepository<Order,Integer> {
    List<Order> findAllByOrderStatus(OrderStatus status);
}
