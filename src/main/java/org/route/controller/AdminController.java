package org.route.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.route.secuirty.dto.AuthResponse;
import org.route.dto.UserRequest;
import org.route.dto.customer.CustomerResponse;
import org.route.dto.restaurant.RestaurantRequest;
import org.route.dto.restaurant.RestaurantResponse;

import org.route.dto.rider.RiderRequest;
import org.route.dto.rider.RiderResponse;
import org.route.model.orderPromotion.Promotion;
import org.route.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final RestaurantService restaurantService;
    private final RiderService riderService;
    private final CustomerService customerService;
    private final PromotionService promotionService;
    private final AdminService adminService;


    @PostMapping("/newAdmin")
    public AuthResponse newAdmin(@Valid @RequestBody UserRequest userRequest){
        return adminService.createAdmin(userRequest);
    }

    //1.Add restaurant.
    @PostMapping("/newRestaurant")
    public AuthResponse addRestaurant(@RequestBody @Valid RestaurantRequest restaurant){
        return restaurantService.createRestaurant(restaurant);
    }

    //2.Remove restaurant.
    @DeleteMapping("/removeRestaurant/{id}")
    public void removeRestaurant(@PathVariable int id){
        restaurantService.deleteRestaurant(id);
    }

    //3.Add rider.
    @PostMapping("/addRider")
    public AuthResponse addRider(@RequestBody RiderRequest rider){
        return riderService.addRider(rider);
    }


    //5.Create promotion.
    @PostMapping("/newPromotion")
    public void createPromotion(@RequestBody @Valid Promotion promotion){
        promotionService.savePromotion(promotion);
    }

    @GetMapping("/restaurants")
    public List<RestaurantResponse> displayRestaurants(){
        return restaurantService.displayRestaurantResponse();
    }

    @GetMapping("/riders")
    public List<RiderResponse> displayRiders(){
        return riderService.displayRiders();
    }

    @GetMapping("/customers")
    public List<CustomerResponse> displayCustomers(){
        return customerService.findAllCustomers();
    }

    @GetMapping("/promotions")
    public List<Promotion> displayPromotions(){
        return promotionService.findAllPromotions();
    }



}
