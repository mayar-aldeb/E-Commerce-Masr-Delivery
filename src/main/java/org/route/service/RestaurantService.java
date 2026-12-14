package org.route.service;

import org.route.dto.order.OrderResponse;
import org.route.exception.OrderException;
import org.route.repository.ReadyOrdersRepository;
import org.route.secuirty.dto.AuthResponse;
import org.route.dto.restaurant.MenuItemRequest;
import org.route.dto.restaurant.MenuItemResponse;
import org.route.dto.restaurant.RestaurantRequest;
import org.route.dto.restaurant.RestaurantResponse;
import org.route.enums.UserRole;
import org.route.exception.RestaurantException;
import lombok.RequiredArgsConstructor;
import org.route.mapper.RestaurantMapper;
import org.route.model.*;
import org.route.model.Items.Combo;
import org.route.model.Items.MenuItem;
import org.route.model.restaurntFilterObserver.RestaurantFilterListener;
import org.route.repository.RestaurantRepo;
import org.route.secuirty.service.AuthService;
import org.route.secuirty.service.MasrDeliveryUserDetailsService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.route.validation.RestaurantValidation;

import java.time.LocalDate;
import java.util.*;


@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepo restaurantRepo;
    private final RestaurantMapper restaurantMapper;
    private final GeocodingService geocodingService;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final OrderService orderService;
    private final CustomerService customerService;
    private final OrderInvoiceService invoiceService;
    private final ReadyOrdersRepository readyOrdersRepository;
    private final MasrDeliveryUserDetailsService userDetailsService;
    private final MenuItemService  menuItemService;




    public List<Restaurant> findAllRestaurants(){
        return restaurantRepo.findAll();
    }

    public void deleteRestaurant(int id){
        try {
            restaurantRepo.deleteById(id);
        }catch (EmptyResultDataAccessException e){
            throw new RestaurantException(HttpStatus.NOT_FOUND,"restaurant not found");
        }
    }

    public Restaurant findRestaurant(int restaurantId){
        return restaurantRepo.findById(restaurantId).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
    }

    public void saveRestaurant(Restaurant restaurant){
        restaurantRepo.save(restaurant);
    }


    public List<MenuItem> findAllMenuItems(int restaurantId){
        Restaurant restaurant=findRestaurant(restaurantId);
        return restaurant.getItems();
    }

    public void addItemToCombo(MenuItem item, Combo combo){
        combo.setPrice(combo.getPrice().add(item.getPrice()));
        combo.setPreparationTime(combo.getPreparationTime()+item.getPreparationTime());
        combo.getComboItems().add(item);
    }

    public void removeItemFromCombo(MenuItem item, Combo combo){
        combo.setPrice(combo.getPrice().subtract(item.getPrice()));
        combo.setPreparationTime(combo.getPreparationTime()-item.getPreparationTime());
        combo.getComboItems().remove(item.getId());
    }

    public List<RestaurantResponse> browseRestaurants(List<RestaurantFilterListener> filters){
        List<Restaurant> filteredRestaurants=findAllRestaurants();
        for(var filter:filters)
            filteredRestaurants= filter.filterRestaurants(filteredRestaurants);
        return filteredRestaurants.stream().map(this::mapToRestaurantResponse).toList();
    }

    public List<RestaurantResponse> searchRestaurants(String search){
        return restaurantRepo.
                findByUsernameContainingIgnoreCaseOrItemsCuisineContainingIgnoreCase(search, search)
                .stream().map(this::mapToRestaurantResponse).toList();
    }

    public Restaurant findRestaurantById(int id){
        Restaurant restaurant =findRestaurant(id);
        RestaurantValidation.isOpen(restaurant);
        return restaurant;
    }



    public Restaurant mapToRestaurant(RestaurantRequest restaurantRequest){
        restaurantRequest.setPassword(passwordEncoder.encode(restaurantRequest.getPassword()));
       return restaurantMapper.toRestaurant(restaurantRequest);
    }

    public RestaurantResponse mapToRestaurantResponse(Restaurant restaurant){
        return restaurantMapper.toRestaurantResponse(restaurant);
    }

    public AuthResponse createRestaurant(RestaurantRequest restaurantRequest){
        Restaurant restaurant = mapToRestaurant(restaurantRequest);
        if(restaurantRepo.existsByEmailIgnoreCase(restaurantRequest.getEmail()))
            throw new RestaurantException(HttpStatus.BAD_REQUEST, "Email already exists");
        try {
            restaurant.getAddress().setCoordinates(geocodingService.getCoordinates(restaurant.getAddress().getDistrict()));
        }catch (RuntimeException e){
            throw new RestaurantException(HttpStatus.NOT_FOUND,e.getMessage());
        }
        RestaurantValidation.validateRate(restaurant.getRate());
        restaurant.setRole(UserRole.RESTAURANT);
        saveRestaurant(restaurant);
        return authService.register(restaurant);
    }

    public MenuItem checkItem(int itemId, Restaurant restaurant){
        return restaurant.getItems().stream().filter(item->item.getId()==itemId).findFirst().orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Item not found"));
    }




    public List<RestaurantResponse> displayRestaurantResponse(){
        return findAllRestaurants().stream().map(restaurantMapper::toRestaurantResponse).toList();
    }

    public List<MenuItemResponse> viewMenuItems(int restaurantId){
        return findAllMenuItems(restaurantId).stream()
                .map(menuItemService::mapToMenuItemResponse).toList();
    }

    private Order getOrder(int orderId){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Restaurant restaurant = restaurantRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
        Order order=orderService.findOrderById(orderId);
        if(!order.getRestaurant().getEmail().equals(restaurant.getEmail()))
            throw new RestaurantException(HttpStatus.FORBIDDEN,"restaurant cannot access order");
        return order;
    }

    public void markOrderAsAccepted(int orderId){
        Order order = getOrder(orderId);
        if(orderService.checkOrderWithUnavailableItems(order)){
            order.getState().cancel(order);
            orderService.cancelOrder(order);
            OrderInvoice invoice=invoiceService.findInvoiceById(order);
            Customer customer=order.getCustomer();
            if(invoice.isPayed()){
                customerService.refundToWallet(customer,order.getTotalPrice());
            }
            throw new OrderException(HttpStatus.BAD_REQUEST,"Order has unavailable Item");
        }
        order.getState().accept(order);
        orderService.saveOrder(order);
    }

    public void markOrderAsPreparing(int orderId){
        Order order=getOrder(orderId);
        order.getState().prepare(order);
        orderService.saveOrder(order);
    }

    public void markOrderAsReady(int orderId){
        Order order=getOrder(orderId);
        OrderInvoice invoice=invoiceService.findInvoiceById(order);
        if(!invoice.isPayed())
            throw new OrderException(HttpStatus.BAD_REQUEST,"order is unpaid cannot be ready.");
        order.getState().ready(order);
        orderService.saveOrder(order);
        readyOrdersRepository.addOrder(order);
    }

    public void toggleItemAvailability(int menuItemId,boolean availability){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Restaurant restaurant = restaurantRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
        MenuItem item=checkItem(menuItemId,restaurant);
        item.setAvailable(availability);
        menuItemService.saveItem(item);
    }

    public void addMenuItem(MenuItemRequest menuItemRequest){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Restaurant restaurant = restaurantRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
        MenuItem item=menuItemService.mapToMenuItem(menuItemRequest);
        item.setRestaurant(restaurant);
        menuItemService.saveItem(item);
        restaurant.setItem(item);
    }

    public void addComboItem( int comboId,int itemId){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Restaurant restaurant = restaurantRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
        Combo combo =menuItemService.findComboById(comboId,restaurant.getId());
        MenuItem item= checkItem(itemId,restaurant);
        addItemToCombo(item, combo);
    }

    public void removeMenuItem(int menuItemId){
        MenuItem item=menuItemService.findMenuItemById(menuItemId);
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Restaurant restaurant = restaurantRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
        if(!item.getRestaurant().getEmail().equals(restaurant.getEmail()))
            throw new RestaurantException(HttpStatus.NOT_FOUND,"Item does not belong to restaurant");
        menuItemService.deleteItem(item);
    }

    public void removeComboItem(int comboId,int itemId){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Restaurant restaurant = restaurantRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
        Combo combo =menuItemService.findComboById(comboId,restaurant.getId());
        MenuItem item=combo.getComboItems().get(itemId);
        if(item==null)
            throw new RestaurantException(HttpStatus.NOT_FOUND,"Item does not exist");
        removeItemFromCombo(item,combo);
    }

    public void adjustStock(int menuItemId,int stock){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Restaurant restaurant = restaurantRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
        MenuItem item=checkItem(menuItemId,restaurant);
        item.setStock(stock+item.getStock());
        menuItemService.saveItem(item);
    }

    public List<OrderResponse> displayTodayOrders(){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Restaurant restaurant = restaurantRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
        return orderService.findAllOrders().stream()
                .filter(o->o.getRestaurant().getId().equals(restaurant.getId()))
                .filter(o->o.getPlacedAt().toLocalDate().equals(LocalDate.now()))
                .map(orderService::toOrderResponse).toList();
    }


}
