package org.route.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.route.secuirty.dto.AuthResponse;
import org.route.secuirty.dto.LoginRequest;
import org.route.dto.customer.CustomerRequest;
import org.route.dto.restaurant.MenuItemResponse;
import org.route.dto.restaurant.RestaurantResponse;
import org.route.model.restaurntFilterObserver.RestaurantFilterListener;
import org.route.secuirty.service.AuthService;
import org.route.service.CustomerService;
import org.route.service.RestaurantService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/main")
@RequiredArgsConstructor
@PreAuthorize("permitAll")
public class LogInController {
//     ========================================
//               Masr Delivery Platform
//     ========================================

    private final AuthService authService;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;



    //1.Login.
    @GetMapping("/login")
    public AuthResponse logIn(@RequestBody @Valid LoginRequest loginRequest) {
        return authService.login(loginRequest);
    }

    //2.Registe.
    @PostMapping("/register")
    public AuthResponse addCustomer(@RequestBody @Valid CustomerRequest customer){
        return customerService.addCustomer(customer);
    }

    //1.Browse restaurants.
    @GetMapping("/restaurants")
    public List<RestaurantResponse> browseRestaurants(@RequestBody List<RestaurantFilterListener> filters) {
        return restaurantService.browseRestaurants(filters);
    }

    // 2.Search.
    @GetMapping("/restaurantsSearch")
    public List<RestaurantResponse> searchRestaurants(@RequestParam String search){
        return restaurantService.searchRestaurants(search);
    }

    //3.Veiw Menu.
    @GetMapping("/menuItems/{restaurantId}")
    public List<MenuItemResponse> browseMenuItems(@PathVariable Integer restaurantId){
        return restaurantService.viewMenuItems(restaurantId);
    }

}
