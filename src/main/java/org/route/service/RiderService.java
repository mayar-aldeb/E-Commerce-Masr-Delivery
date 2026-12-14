package org.route.service;

import lombok.RequiredArgsConstructor;
import org.route.dto.order.OrderResponse;
import org.route.model.Customer;
import org.route.model.Restaurant;
import org.route.repository.ReadyOrdersRepository;
import org.route.secuirty.dto.AuthResponse;
import org.route.dto.rider.RiderRequest;
import org.route.dto.rider.RiderResponse;
import org.route.enums.UserRole;
import org.route.exception.RiderException;
import org.route.mapper.RiderMapper;
import org.route.model.Order;
import org.route.model.Rider;
import org.route.repository.RiderRepo;
import org.route.secuirty.service.AuthService;
import org.route.secuirty.service.MasrDeliveryUserDetailsService;
import org.route.validation.RiderValidation;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class RiderService {
    private final RiderRepo riderRepo;
    private final RiderMapper riderMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final MasrDeliveryUserDetailsService userDetailsService;
    private final CustomerService customerService;
    private final ReadyOrdersRepository readyOrdersRepository;
    private final OrderService orderService;


    public AuthResponse addRider(RiderRequest riderRequest){
        if(riderRepo.existsByEmailIgnoreCase(riderRequest.getEmail())){
            throw new RiderException(HttpStatus.BAD_REQUEST, "Email already exists");
        }
        Rider rider=riderMapper.toEntity(riderRequest);
        rider.setPassword(passwordEncoder.encode(rider.getPassword()));
        rider.setRole(UserRole.RIDER);
        rider.setAvailable(true);
        saveRider(rider);
        return authService.register(rider);
    }


    public List<RiderResponse> displayRiders(){
        return riderRepo.findAll().stream().map(riderMapper::toResponse).toList();
    }

    public Rider findRiderById(int riderId){
        return riderRepo.findById(riderId).orElseThrow(()->new RiderException(HttpStatus.NOT_FOUND,"Rider not found"));
    }

    public void saveRider(Rider rider){
        riderRepo.save(rider);
    }

    public void assignOrderToRider(Rider rider,Order order){
        rider.setDistrict(order.getDeliveryAddress().getDistrict());
        rider.setActiveOrder(order);
    }

    public void deliverOrder(Rider rider,Order order){
        rider.setDistrict(null);
        rider.setCompletedOrders(rider.getCompletedOrders()+1);
        rider.setActiveOrder(null);
        rider.getCompletedDeliveries().addFirst(order);
    }

    public void goOnDuty(){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Rider rider = riderRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RiderException(HttpStatus.NOT_FOUND,"Rider not found"));
        if(rider.isAvailable())
            throw new RiderException(HttpStatus.BAD_REQUEST,"rider is already on duty.");
        rider.setAvailable(true);
        saveRider(rider);
    }

    public void goOffDuty(){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Rider rider = riderRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RiderException(HttpStatus.NOT_FOUND,"Rider not found"));
        if(!rider.isAvailable())
            throw new RiderException(HttpStatus.BAD_REQUEST,"rider is already off duty.");
        rider.setAvailable(false);
        saveRider(rider);
    }

    public void assignOrder(){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Rider rider = riderRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RiderException(HttpStatus.NOT_FOUND,"Rider not found"));
        RiderValidation.validateRider(rider);
        if(rider.getActiveOrder()!=null)
            throw new RiderException(HttpStatus.BAD_REQUEST,"Rider is already has order.");
        Order order=readyOrdersRepository.peekReadyOrder();
        order.getState().assign(order);
        readyOrdersRepository.removeReadyOrder();
        assignOrderToRider(rider,order);
        saveRider(rider);
        orderService.saveOrder(order);
    }

    public void markPickedUp(){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Rider rider = riderRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RiderException(HttpStatus.NOT_FOUND,"Rider not found"));
        if(rider.getActiveOrder()==null)
            throw new RiderException(HttpStatus.BAD_REQUEST,"rider has no orders assigned.");
        Order order=rider.getActiveOrder();
        order.getState().outForDelivery(order);
        orderService.saveOrder(order);
    }

    public OrderResponse viewAssignedOrder(){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Rider rider = riderRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RiderException(HttpStatus.NOT_FOUND,"Rider not found"));
        if(rider.getActiveOrder()==null)
            throw new RiderException(HttpStatus.BAD_REQUEST,"rider has no orders assigned.");
        Order order=rider.getActiveOrder();
        return orderService.toOrderResponse(order);
    }

    public void deliverOrder(){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Rider rider = riderRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RiderException(HttpStatus.NOT_FOUND,"Rider not found"));
        if(rider.getActiveOrder()==null)
            throw new RiderException(HttpStatus.BAD_REQUEST,"rider has no orders assigned.");
        Order order=rider.getActiveOrder();
        Restaurant restaurant =order.getRestaurant();
        Customer customer=order.getCustomer();
        order.getState().deliver(order);
        deliverOrder(rider,order);
        customerService.setCompletedOrderToCustomer(customer,order);
        restaurant.setCompletedOrders(restaurant.getCompletedOrders()+1);
        saveRider(rider);
        orderService.saveOrder(order);
    }

    public List<OrderResponse> personalDeliveryStatistics(){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Rider rider = riderRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new RiderException(HttpStatus.NOT_FOUND,"Rider not found"));
        return rider.getCompletedDeliveries().stream().map(orderService::toOrderResponse).toList();
    }



}
