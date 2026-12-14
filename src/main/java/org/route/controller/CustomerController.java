package org.route.controller;

import lombok.RequiredArgsConstructor;
import org.route.dto.order.OrderRequest;
import org.route.dto.order.OrderResponse;
import org.route.dto.order.orderStatusResponse;
import org.route.service.CustomerService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RequiredArgsConstructor
@RestController
@RequestMapping("/customer")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {
//       ========================================
//                Customer Platform
//       ========================================
    private final CustomerService customerService;


    //4.Place Order.
    @PostMapping("/newOrder")
    public void createOrder(@RequestBody OrderRequest orderRequest){
        customerService.placeOrder(orderRequest);
    }

    //5.Pay from wallet.
    @PostMapping("/payOrder/{orderId}")
    public void payOrder(@PathVariable int orderId){
        customerService.payInvoice(orderId);
    }

    //6.Track order.
    @GetMapping("/orderStatus/{orderId}")
    public orderStatusResponse orderStatus(@PathVariable int orderId){
        return customerService.trackOrder(orderId);
    }

    //7.Cancel order.
    @PostMapping("/cancelOrder/{orderId}")
    public void cancelOrder(@PathVariable int orderId){
        customerService.cancelOrder(orderId);
    }

    //8.Order history.
    @GetMapping("/customerOrders/{customerId}")
    public List<OrderResponse> displayOrders(){
        return customerService.displayOrdersHistory();
    }
}
