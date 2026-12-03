package org.route.dto.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.route.dto.customer.AddressRequest;
import org.route.dto.customer.CustomerResponse;
import org.route.enums.OrderStatus;
import org.route.model.Address;
import org.route.model.orderStatus.OrderState;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class OrderResponse {
    private CustomerResponse customer;
    private AddressRequest deliveryAddress;
    private List<OrderItemResponse> items;
    private LocalDateTime placedAt;
    private OrderStatus orderStatus;
    private BigDecimal totalPrice;
    private OrderState state;
    private int orderPriority;
}
