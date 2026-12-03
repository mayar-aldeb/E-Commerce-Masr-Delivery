package org.route.repository;

import org.route.model.OrderInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderInvoiceRepo  extends JpaRepository<OrderInvoice,Integer> {
}
