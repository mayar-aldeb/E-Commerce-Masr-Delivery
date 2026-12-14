package org.route.controller;

import lombok.RequiredArgsConstructor;
import org.route.dto.order.OrderResponse;
import org.route.service.RiderService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/rider")
@PreAuthorize("hasRole('RIDER')")

public class RiderController {
//    ========================================
//              Rider Platform
//    ========================================
    private final RiderService riderService;
    //1.Go on duty.
    @PatchMapping("/onDuty")
    public void onDuty() {
        riderService.goOnDuty();
    }

    //2.Go off duty.
    @PatchMapping("/offDuty")
    public void offDuty() {
        riderService.goOffDuty();
    }

    //3.assign order.
    @PatchMapping("/newOrder")
    public void assignOrder() {
        riderService.assignOrder();
    }

    //4.View the currently assigned order.
    @GetMapping("/assignedOrder")
    public OrderResponse assignedOrder() {
        return riderService.viewAssignedOrder();
    }

    //5.Mark order picked up.
    @PatchMapping("/pickUp")
    public void markPickedUp() {
        riderService.markPickedUp();
    }

    //6.Mark order delivered.
    @PatchMapping("/deliverOrder")
    public void deliverOrder() {
        riderService.deliverOrder();
    }

    //7.View personal delivery statistics.
    @GetMapping("/personalDeliveryStatistics")
    public List<OrderResponse> personalDeliveryStatistics() {
        return riderService.personalDeliveryStatistics();
    }




}
