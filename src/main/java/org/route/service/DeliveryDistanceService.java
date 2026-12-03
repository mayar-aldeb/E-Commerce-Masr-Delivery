package org.route.service;

import lombok.RequiredArgsConstructor;
import org.route.model.Coordinates;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeliveryDistanceService {
    private final RoutingService routingService;

    public double calculate(Coordinates restaurantAddress, Coordinates customerAddress){
        return routingService.calculateDistance(restaurantAddress, customerAddress);
    }

}
