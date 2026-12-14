package org.route.service;

import jakarta.transaction.Transactional;
import org.route.dto.order.OrderItemRequest;
import org.route.dto.order.OrderRequest;
import org.route.dto.order.OrderResponse;
import org.route.dto.order.orderStatusResponse;
import org.route.dto.restaurant.MenuItemResponse;
import org.route.enums.OrderStatus;
import org.route.exception.OrderException;
import org.route.model.OrderInvoice;
import org.route.secuirty.dto.AuthResponse;
import org.route.dto.customer.CustomerRequest;
import org.route.dto.customer.CustomerResponse;
import org.route.enums.CustomerLoyaltyTier;
import org.route.enums.UserRole;
import org.route.exception.CustomerException;
import lombok.RequiredArgsConstructor;
import org.route.mapper.AddressMapper;
import org.route.mapper.CustomerMapper;
import org.route.model.Address;
import org.route.model.Customer;
import org.route.model.Order;
import org.route.repository.CustomerRepo;
import org.route.secuirty.service.AuthService;
import org.route.secuirty.service.MasrDeliveryUserDetailsService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.route.validation.CustomerValidation;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerMapper customerMapper;
    private final GeocodingService geocodingService;
    private final CustomerRepo customerRepo;
    private final AddressMapper addressMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final OrderService orderService;
    private final MasrDeliveryUserDetailsService userDetailsService;
    private final OrderInvoiceService invoiceService;


    private void updateLoyaltyTier(Customer customer){
        if(customer.getCompletedOrders()>30)
            customer.setLoyaltyTier(CustomerLoyaltyTier.GOLD);
        else if(customer.getCompletedOrders()>9)
            customer.setLoyaltyTier(CustomerLoyaltyTier.SILVER);
    }

    private Customer mapToCustomer(CustomerRequest customerRequest){
        Address address=addressMapper.maptoAddress(customerRequest.getAddress());

        try {
            address.setCoordinates(geocodingService.getCoordinates(address.getDistrict()));

        }catch (RuntimeException e){
            throw new CustomerException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        Customer customer= customerMapper.toCustomer(customerRequest);
        customer.getAddresses().add(address);
        customer.setRole(UserRole.CUSTOMER);
        customer.setPassword(passwordEncoder.encode(customerRequest.getPassword()));
        return customer;
    }

    public CustomerResponse mapToCustomerResponse(Customer customer){
        return customerMapper.toCustomerResponse(customer);
    }

    public AuthResponse addCustomer(CustomerRequest customerRequest){
        Customer customer=mapToCustomer(customerRequest);
        if(customerRepo.existsByEmailIgnoreCase(customer.getEmail()))
            throw new CustomerException(HttpStatus.BAD_REQUEST, "Email already exists");
        saveCustomer(customer);
        return authService.register(customer);
    }

    public void saveCustomer(Customer customer){
        customerRepo.save(customer);
    }

    public List<CustomerResponse> findAllCustomers(){
        return findAll().stream().map(this::mapToCustomerResponse).toList();
    }

    public List<Customer> findAll(){
        return customerRepo.findAll();
    }

    private void payFromWallet(Customer customer,BigDecimal invoiceBalance){
        CustomerValidation.validateBalance(customer,invoiceBalance);
        customer.setBalance(customer.getBalance().subtract(invoiceBalance));
        saveCustomer(customer);
    }

    public void refundToWallet(Customer customer,BigDecimal balance){
        customer.setBalance(customer.getBalance().add(balance));
        saveCustomer(customer);
    }

    public void setCompletedOrderToCustomer(Customer customer,Order order){
        customer.setCompletedOrders(customer.getCompletedOrders()+1);
        customer.setLastOrder(order.getPlacedAt());
        updateLoyaltyTier(customer);
    }

    @Transactional
    public void placeOrder(OrderRequest orderRequest){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Customer customer=customerRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new CustomerException(HttpStatus.NOT_FOUND,"Customer not found"));
        Order order =orderService.mapToOrder(orderRequest,customer);
        if(order.getRestaurant().getItems().isEmpty())
            throw new OrderException(HttpStatus.BAD_REQUEST, "Restaurant has no items");
        for(OrderItemRequest itemRequest :orderRequest.getItemsRequest())
            orderService.addItemToOrder(order, itemRequest.getItemId(), itemRequest.getQuantity());
        orderService.placeOrder(order);
        invoiceService.setInvoice(order,order.getCustomer(),orderRequest.getPromotionCode());
        orderService.saveOrder(order);
    }

    private Order getOrder(int orderId){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Customer customer=customerRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new CustomerException(HttpStatus.NOT_FOUND,"Customer not found"));
        Order order =orderService.findOrderById(orderId);
        if(!order.getCustomer().getEmail().equals(customer.getEmail()))
            throw new OrderException(HttpStatus.FORBIDDEN, "customer cannot access different customer's orders");
        return order;
    }

    public void payInvoice(int orderId){
        Order order =getOrder(orderId);
        if(order.getOrderStatus()== OrderStatus.CANCELLED)
            throw new OrderException(HttpStatus.BAD_REQUEST, "Order cancelled");

        OrderInvoice invoice =invoiceService.findInvoiceById(order);
        if(invoice.isPayed()){
            throw new OrderException(HttpStatus.BAD_REQUEST, "Order payment already paid");
        }
        payFromWallet(order.getCustomer(),invoiceService.calculateTotal(invoice));
        invoice.setPayed(true);
        invoiceService.saveInvoice(invoice);
    }

    public orderStatusResponse trackOrder(int orderId){
        Order order =getOrder(orderId);
        Duration elapsedTime = Duration.between(order.getPlacedAt(), LocalDateTime.now());
        return new orderStatusResponse(order.getOrderStatus(), elapsedTime);
    }

    public void cancelOrder(int  orderId){
        Order order = getOrder(orderId);;
        orderService.cancelOrder(order);
        OrderInvoice invoice=invoiceService.findInvoiceById(order);
        if(invoice.isPayed())
            refundToWallet(order.getCustomer(),order.getTotalPrice());
    }

    public List<OrderResponse> displayOrdersHistory(){
        String userEmail = userDetailsService.getCurrentUser().getUsername();
        Customer customer=customerRepo.findByEmailIgnoreCase(userEmail).orElseThrow(()->new CustomerException(HttpStatus.NOT_FOUND,"Customer not found"));
        Comparator<Order> comparator=Comparator.comparing(Order::getPlacedAt).reversed();
        return orderService.findAllOrdersBerCustomer(customer).stream().
                sorted(comparator).map(orderService::toOrderResponse).toList();
    }




}
