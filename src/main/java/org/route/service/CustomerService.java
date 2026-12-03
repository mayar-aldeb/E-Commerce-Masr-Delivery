package org.route.service;

import org.route.dto.customer.CustomerRequest;
import org.route.dto.customer.CustomerResponse;
import org.route.enums.CustomerLoyaltyTier;
import org.route.exception.CustomerException;
import lombok.RequiredArgsConstructor;
import org.route.mapper.CustomerMapper;
import org.route.model.Customer;
import org.route.model.Order;
import org.route.repository.CustomerRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.route.validation.CustomerValidation;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerMapper customerMapper;
    private final GeocodingService geocodingService;
    private final CustomerRepo customerRepo;


    public void updateLoyaltyTier(Customer customer){
        if(customer.getCompletedOrders()>30)
            customer.setLoyaltyTier(CustomerLoyaltyTier.GOLD);
        else if(customer.getCompletedOrders()>9)
            customer.setLoyaltyTier(CustomerLoyaltyTier.SILVER);
    }

    public Customer mapToCustomer(CustomerRequest customerRequest){
        try {
            customerRequest.getAddress().setCoordinates(geocodingService.getCoordinates(customerRequest.getAddress().getDistrict()));

        }catch (RuntimeException e){
            throw new CustomerException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        return customerMapper.toCustomer(customerRequest);
    }

    public CustomerResponse mapToCustomerResponse(Customer customer){
        return customerMapper.toCustomerResponse(customer);
    }

    public void addCustomer(CustomerRequest customerRequest){
        Customer customer=mapToCustomer(customerRequest);
        customerRepo.save(customer);
    }

    public List<CustomerResponse> findAllCustomers(){
        return customerRepo.findAll().stream().map(this::mapToCustomerResponse).toList();
    }

    public List<Customer> findAll(){
        return customerRepo.findAll();
    }

    public void payFromWallet(Customer customer,BigDecimal invoiceBalance){
        CustomerValidation.validateBalance(customer,invoiceBalance);
        customer.setBalance(customer.getBalance().subtract(invoiceBalance));
    }

    public void refundToWallet(Customer customer,BigDecimal balance){
        customer.setBalance(customer.getBalance().add(balance));
    }

    public void setCompletedOrderToCustomer(Customer customer,Order order){
        customer.setCompletedOrders(customer.getCompletedOrders()+1);
        customer.setLastOrder(order.getPlacedAt());
        updateLoyaltyTier(customer);
    }

    public Customer findCustomerById(int customerId){
        return customerRepo.findById(customerId).orElseThrow(()->new CustomerException(HttpStatus.NOT_FOUND,"Customer not found"));
    }


}
