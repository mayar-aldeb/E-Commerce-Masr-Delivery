package org.route.dto.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.route.dto.customer.AddressResponse;
import org.route.model.Address;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class OrderRequest {

    private int customerId;
    private int restaurantId;
    private AddressResponse deliveryAddress;
    private List<OrderItemRequest> items;
    private String promotionCode;

}
