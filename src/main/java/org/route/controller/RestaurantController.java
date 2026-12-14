package org.route.controller;

import lombok.RequiredArgsConstructor;
import org.route.dto.order.OrderResponse;
import org.route.dto.restaurant.MenuItemRequest;
import org.route.service.RestaurantService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/restaurant")
@PreAuthorize("hasRole('RESTAURANT')")
public class RestaurantController {
//     ========================================
//               Restaurant Platform
//     ========================================

    private final RestaurantService restaurantService;

    //1.Accept or reject pending order.
    @PatchMapping("/acceptOrder/{orderId}")
    public void acceptOrder(@PathVariable int orderId){
        restaurantService.markOrderAsAccepted(orderId);
    }

    //2.Mark an order preparing.
    @PatchMapping("/prepareOrder/{orderId}")
    public void prepareOrder(@PathVariable int orderId){
        restaurantService.markOrderAsPreparing(orderId);
    }

    //3.Mark an order ready.
    @PatchMapping("/readyOrder/{orderId}")
    public void readyOrder(@PathVariable int orderId){
        restaurantService.markOrderAsReady(orderId);
    }

    //4.Make item available.
    @PatchMapping("/availableItem")
    public void availableItem(@RequestParam int menuItemId){
        restaurantService.toggleItemAvailability(menuItemId,true);
    }

    //5.Make item unavailable.
    @PatchMapping("/unavailableItem")
    public void unavailableItem(@RequestParam int menuItemId){
        restaurantService.toggleItemAvailability(menuItemId,false);
    }

    //6.Add menu item.
    @PostMapping("/newMenuItem")
    public void createMenuItem(@RequestBody MenuItemRequest menuItemRequest){
        restaurantService.addMenuItem(menuItemRequest);
    }

    //7.Remove menu item.
    @DeleteMapping("/removeMenuItem")
    public void removeMenuItem(@RequestParam int menuItemId){
        restaurantService.removeMenuItem(menuItemId);
    }
    
    //8.add item to combo.
    @PostMapping("/newComboItem")
    public void addComboItem(@RequestParam int comboId,@RequestParam int menuItemId){
        restaurantService.addComboItem(comboId,menuItemId);
    }

    //9.remove item from combo.
    @DeleteMapping("/removeComboItem")
    public void removeComboItem(@RequestParam int comboId,@RequestParam int menuItemId){
        restaurantService.removeComboItem(comboId,menuItemId);
    }

    //10.Adjust daily stock.
    @PatchMapping("/newStock")
    public void newStock(@RequestParam int menuItemId,@RequestParam int stock){
        restaurantService.adjustStock(menuItemId,stock);
    }

    //11.View today’s orders and revenue.
    @GetMapping("/newOrders")
    public List<OrderResponse> newOrders(){
        return restaurantService.displayTodayOrders();
    }

}
