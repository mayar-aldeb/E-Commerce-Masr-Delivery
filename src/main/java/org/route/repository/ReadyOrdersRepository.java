package org.route.repository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.route.enums.OrderStatus;
import org.route.enums.UserRole;
import org.route.exception.OrderException;
import org.route.exception.RiderException;
import org.route.model.Order;
import org.route.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

@Repository
@RequiredArgsConstructor
public class ReadyOrdersRepository {
    private final OrderRepo orderRepo;
    private final Queue<Integer> readyOrders=new PriorityQueue<>();

    public Order peekReadyOrder() {
        if(readyOrders.isEmpty())
            throw new RiderException(HttpStatus.NOT_FOUND,"no ready orders to deliver.");
        return orderRepo.findById(readyOrders.peek()).orElseThrow(()->new OrderException(HttpStatus.NOT_FOUND,"Order not found."));
    }
    public void removeReadyOrder() {
        readyOrders.poll();
    }


    public void addOrder(Order order) {
        readyOrders.add(order.getId());
    }

    @PostConstruct
    public void initializeQueue() {
        orderRepo.findReadyOrders()
                .forEach(readyOrders::offer);
    }


}
