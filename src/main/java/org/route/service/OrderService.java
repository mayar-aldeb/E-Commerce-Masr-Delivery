package org.route.service;

import org.route.dto.order.OrderRequest;
import org.route.dto.order.OrderResponse;
import org.route.enums.CustomerLoyaltyTier;
import org.route.enums.OrderStatus;
import org.route.exception.OrderException;
import lombok.RequiredArgsConstructor;
import org.route.exception.RestaurantException;
import org.route.mapper.OrderMapper;
import org.route.model.*;
import org.route.model.Items.Combo;
import org.route.model.Items.MenuItem;
import org.route.model.Items.OrderItem;
import org.route.repository.OrderItemRepo;
import org.route.repository.OrderRepo;
import org.route.repository.RestaurantRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.route.validation.RestaurantValidation;

import java.math.BigDecimal;
import java.util.List;


@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepo  orderRepo;
    private final OrderMapper orderMapper;
    private final OrderItemRepo orderItemRepo;
    private final MenuItemService menuItemService;
    private final RestaurantRepo restaurantRepo;


    public BigDecimal calculateSubTotal(OrderItem item){
        return item.getItem().calculatePrice().multiply(BigDecimal.valueOf(item.getQuantity()));
    }

    public void calculateOrderTotalPrice(Order order){
        BigDecimal totalPrice= BigDecimal.valueOf(0);
        for(OrderItem orderItem:order.getItems()){
            totalPrice=totalPrice.add(calculateSubTotal(orderItem));
        }
        order.setTotalPrice(totalPrice);
    }

    public void createOrderItem(Order order,OrderItem newOrderItem){
        OrderItem orderItem=order.getItems().stream()
                .filter(orderItem1 -> orderItem1.getItem()
                    .equals(newOrderItem.getItem())).findFirst().orElse(null);
        if(orderItem!=null){
            orderItem.setQuantity(orderItem.getQuantity()+newOrderItem.getQuantity());
        }
        else {
            orderItem = newOrderItem;
            order.getItems().add(orderItem);
        }
        saveOrderItem(orderItem);
    }

    public void saveOrderItem(OrderItem orderItem){
        orderItemRepo.save(orderItem);
    }

    public Order findOrderById(int orderId){
        return orderRepo.findById(orderId).orElseThrow(()->new OrderException(HttpStatus.NOT_FOUND,"Order ID not found!"));
    }

    public void addItemToOrder(Order order,int menuItemId,int quantity){
        MenuItem menuItem= menuItemService.findMenuItemById(menuItemId);
        if(!menuItem.getRestaurant().getId().equals(order.getRestaurant().getId()))
            throw new RestaurantException(HttpStatus.FORBIDDEN,"item does not belong to restaurant");
        if(menuItem instanceof Combo combo){
            if(combo.getComboItems().isEmpty())
                throw new OrderException(HttpStatus.BAD_REQUEST,"you can't add empty combo.");
        }
        RestaurantValidation.validateItem(menuItem);
        RestaurantValidation.validateStock(menuItem,quantity);
        OrderItem orderItem = new OrderItem(quantity,menuItem) ;
        orderItem.getItem().setStock(menuItem.getStock()-quantity);
        menuItemService.saveItem(orderItem.getItem());
        createOrderItem(order,orderItem);
    }

    public List<Order> findAllOrders(){
        return orderRepo.findAll();
    }


    public void cancelOrder(Order order){
        order.getState().cancel(order);
        for(OrderItem orderItem:order.getItems()){
            orderItem.getItem().setStock(orderItem.getItem().getStock()+orderItem.getQuantity());
            menuItemService.saveItem(orderItem.getItem());
        }
        saveOrder(order);
    }

    public void placeOrder(Order order){
        order.setOrderStatus(OrderStatus.PLACED);
        order.setOrderPriority(order.getCustomer().getLoyaltyTier() == CustomerLoyaltyTier.GOLD ? 0 : 1);
        calculateOrderTotalPrice(order);
    }

    public void saveOrder(Order order){
        orderRepo.save(order);
    }

    public boolean checkOrderWithUnavailableItems(Order order){
        return order.getItems().stream()
                .anyMatch(item->!item.getItem().isAvailable());
    }

    public OrderResponse toOrderResponse(Order order){
        return orderMapper.toOrderResponse(order);
    }

    public Order mapToOrder(OrderRequest orderRequest,Customer customer){
        Order order= orderMapper.toOrder(orderRequest);
        Restaurant restaurant= restaurantRepo.findById(orderRequest.getRestaurantId()).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found!"));
        order.setRestaurant(restaurant);
        order.setCustomer(customer);
        return order;
    }

    public List<Order> findAllOrdersBerCustomer(Customer customer){
        return orderRepo.findAllByCustomer(customer);
    }

}
