package org.route.model;

import org.route.enums.OrderStatus;
import org.route.model.orderStatus.*;

public class OrderStateFactory {
    public static OrderState getState(OrderStatus status) {
        return switch (status) {
            case PLACED -> new PlacedState();
            case ACCEPTED -> new AcceptState();
            case PREPARING -> new PreparingState();
            case READY -> new ReadyState();
            case ASSIGNED -> new AssignedState();
            case OUT_FOR_DELIVERY -> new OutForDeliveryState();
            case DELIVERED -> new DeliveredState();
            case CANCELLED -> new CancelState();
        };
    }
}
