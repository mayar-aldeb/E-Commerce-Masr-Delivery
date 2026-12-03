package org.route.repository;

import org.route.model.Items.OrderItem;
import org.route.model.Items.OrderItemId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepo extends JpaRepository<OrderItem, OrderItemId> {
}
