package org.route.service;


import org.route.secuirty.dto.AuthResponse;
import org.route.dto.OrdersOfCustomer;
import org.route.dto.RestaurantRevenuesResponse;
import org.route.dto.UserRequest;
import org.route.dto.customer.CustomerResponse;
import org.route.dto.restaurant.MenuItemResponse;
import org.route.dto.restaurant.RestaurantResponse;
import org.route.enums.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.route.enums.UserRole;
import org.route.exception.CustomerException;
import org.route.exception.ReportException;
import org.route.mapper.*;
import org.route.model.*;
import org.route.model.Items.MenuItem;
import org.route.model.Items.OrderItem;
import org.route.secuirty.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.route.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService  {

    private final OrderInvoiceService invoiceService;
    private final RestaurantService restaurantService;
    private final OrderService orderService;
    private final CustomerService customerService;
    private final UserMapper userMapper;
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final MenuItemService  menuItemService;



    public AuthResponse createAdmin(UserRequest userRequest) {
        if(userRepo.existsByEmailIgnoreCase(userRequest.getEmail())){
            throw new CustomerException(HttpStatus.BAD_REQUEST, "Email already exists");
        }
        User user = userMapper.mapToUser(userRequest);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(UserRole.ADMIN);
        userRepo.save(user);
        return authService.register(user);
    }


    public BigDecimal calculateTotalRevenue(LocalDate startDate, LocalDate endDate ){
        if(endDate.isBefore(startDate))
            throw new ReportException(HttpStatus.BAD_REQUEST, "End date is before start date");
        BigDecimal [] totalSum = {BigDecimal.valueOf(0)};
        invoiceService.findAllInvoices().stream().
                filter(invoice -> invoice.getOrderDate().toLocalDate().isAfter(startDate)||
                        invoice.getOrderDate().toLocalDate().equals(startDate)).
                filter(invoice -> invoice.getOrderDate().toLocalDate().isBefore(endDate)||
                        invoice.getOrderDate().toLocalDate().equals(endDate)).
                forEach(invoice ->
                   totalSum[0]=totalSum[0].add(invoiceService.calculateTotal(invoice))
                 );
        return totalSum[0];
    }

    public RestaurantRevenuesResponse mapToRestaurantRevenuesResponse(Restaurant restaurant,BigDecimal totalRevenue){
        RestaurantRevenuesResponse response = new RestaurantRevenuesResponse();
        response.setRestaurantId(restaurant.getId());
        response.setRestaurantName(restaurant.getUsername());
        response.setRestaurantRevenues(totalRevenue);
        return  response;
    }

    public List<RestaurantRevenuesResponse> displayTopFiveRestaurants(int month, int year){
        if(month>12)
            throw new ReportException(HttpStatus.BAD_REQUEST, "Month must be between 1 and 12");
        if(year<2000||year>2026)
            throw new ReportException(HttpStatus.BAD_REQUEST, "Year must be between 2000 and 2026");
        Map<Integer,BigDecimal> restaurantsRevenues=new HashMap<>();
        orderService.findAllOrders().stream().
                filter(order -> order.getPlacedAt().getMonthValue()== month).
                filter(order -> order.getPlacedAt().getYear()==year).
                filter(order -> order.getOrderStatus()!=OrderStatus.CANCELLED).
                forEach(order ->{
                if(restaurantsRevenues.containsKey(order.getRestaurant().getId())){
                    restaurantsRevenues.put(order.getRestaurant().getId(),
                            order.getTotalPrice().
                                    add(restaurantsRevenues.get(order.getRestaurant().getId())));
                }
                else
                    restaurantsRevenues.put(order.getRestaurant().getId(),order.getTotalPrice());
                });
        return restaurantsRevenues.entrySet().stream().
                sorted(Map.Entry.<Integer, BigDecimal>comparingByValue().reversed()).
                limit(5)
                .map(entry->
                        mapToRestaurantRevenuesResponse(
                                restaurantService.findRestaurantById(entry.getKey())
                                ,entry.getValue()))
                .toList();

    }

    public double calculateAverageOrder( String district){
        double avg= orderService.findAllOrders().stream().
                filter(order -> order.getDeliveryAddress().getDistrict().equals(district)).
                mapToDouble(o->o.getTotalPrice().doubleValue()).
                average().orElse(0.0);
        if(avg==0.0)
            throw new ReportException(HttpStatus.BAD_REQUEST,"no orders in this district.");
        return avg;
    }


    public List<RestaurantResponse> filterRestaurants(double rate,int completedOrders){
       return restaurantService.findAllRestaurants().stream().
                filter(restaurant -> restaurant.getRate()>rate).
                filter(restaurant -> restaurant.getCompletedOrders()>=completedOrders).
                map(restaurantService::mapToRestaurantResponse).
                toList();
    }

    public Map<OrderStatus,Long> countOrdersPerStatus(){
        return orderService.findAllOrders().stream().
                map(Order::getOrderStatus).
                collect(Collectors.groupingBy(
                        Function.identity(),Collectors.counting()));
    }


    public MenuItemResponse displayFrequentlyMenuItem(){
        MenuItem menuItem= orderService.findAllOrders().stream()
        .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getItem)
                .collect(Collectors.groupingBy(Function.identity(),Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        return menuItemService.mapToMenuItemResponse(menuItem);
    }

    public OrdersOfCustomer displayOrdersOfCustomer(int customerId){
        Comparator<Order> comparator=Comparator.comparing(Order::getPlacedAt).reversed();
        BigDecimal[] totalSpend={new BigDecimal(0)};
        OrdersOfCustomer ordersOfCustomer = new OrdersOfCustomer();
        orderService.findAllOrders().stream().
                filter(order -> order.getCustomer().getId()==customerId).
                sorted(comparator).forEach(order->{
                    ordersOfCustomer.getOrders().add(orderService.toOrderResponse(order));
                    totalSpend[0]=totalSpend[0].add(order.getTotalPrice());
                });
        ordersOfCustomer.setTotalSpend(totalSpend[0]);
        return ordersOfCustomer;
    }

    public int findPeakHour(){
        return orderService.findAllOrders().stream().
                map(order -> order.getPlacedAt().getHour()).
                collect(Collectors.groupingBy(
                        Function.identity(),Collectors.counting())).
                entrySet().
                stream().
                max(Map.Entry.comparingByValue()).
                map(Map.Entry::getKey).
                orElse(0);
    }

    public List<CustomerResponse> findNotActiveCustomers(){
       return customerService.findAll().stream()
               .filter(customer ->
                        customer.getLastOrder()==null||
                                ChronoUnit.DAYS.between(customer.getLastOrder(),LocalDateTime.now())>30)
               .map(customerService::mapToCustomerResponse).toList();

    }


}
