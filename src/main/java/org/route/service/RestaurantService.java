package org.route.service;

import org.route.dto.restaurant.MenuItemRequest;
import org.route.dto.restaurant.MenuItemResponse;
import org.route.dto.restaurant.RestaurantRequest;
import org.route.dto.restaurant.RestaurantResponse;
import org.route.exception.RestaurantException;
import lombok.RequiredArgsConstructor;
import org.route.mapper.MenuItemMapper;
import org.route.mapper.RestaurantMapper;
import org.route.model.*;
import org.route.model.Items.Combo;
import org.route.model.Items.MenuItem;
import org.route.model.restaurntFilterObserver.RestaurantFilterListener;
import org.route.repository.RestaurantRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.route.validation.RestaurantValidation;

import java.util.*;


@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepo restaurantRepo;
    private final RestaurantMapper restaurantMapper;
    private final GeocodingService geocodingService;
    private final MenuItemMapper menuItemMapper;





    public List<Restaurant> findAllRestaurants(){
        return restaurantRepo.findAll();
    }

    public void deleteRestaurant(int id){
        if(!restaurantRepo.existsById(id))
            throw new RestaurantException(HttpStatus.NOT_FOUND,"restaurant not found");
        restaurantRepo.deleteById(id);
    }


    public List<MenuItem> findAllMenuItems(int restaurantId){
        Restaurant restaurant=restaurantRepo.findById(restaurantId).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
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

    public List<Restaurant> browseRestaurants(List<RestaurantFilterListener> filters){
        List<Restaurant> filteredRestaurants=  restaurantRepo.findAll();
        for(var filter:filters)
            filteredRestaurants= filter.filterRestaurants(filteredRestaurants);
        return filteredRestaurants;
    }

    public List<Restaurant> searchRestaurants(String search){
        return restaurantRepo.findAll().stream()
                 .filter(restaurant -> restaurant
                         .getItems()
                         .stream()
                         .map(item->item.getCuisine().toLowerCase())
                         .toList()
                         .contains(search.toLowerCase()) ||
                        restaurant.getName().toLowerCase().contains(search.toLowerCase())).toList();

    }

    public Restaurant findRestaurantById(int id){
        Restaurant restaurant =restaurantRepo.findById(id).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Restaurant not found"));
        RestaurantValidation.isOpen(restaurant);
        return restaurant;
    }

    public Restaurant mapToRestaurant(RestaurantRequest restaurantRequest){
       return restaurantMapper.toRestaurant(restaurantRequest);
    }

    public RestaurantResponse mapToRestaurantResponse(Restaurant restaurant){
        return restaurantMapper.toRestaurantResponse(restaurant);
    }

    public void createRestaurant(RestaurantRequest restaurantRequest){
        Restaurant restaurant = mapToRestaurant(restaurantRequest);
        try {
            restaurant.getAddress().setCoordinates(geocodingService.getCoordinates(restaurant.getAddress().getDistrict()));
        }catch (RuntimeException e){
            throw new RestaurantException(HttpStatus.NOT_FOUND,e.getMessage());
        }
        RestaurantValidation.validateRate(restaurant.getRate());
        restaurantRepo.save(restaurant);
    }

    public MenuItem checkItem(int itemId, Restaurant restaurant){
        return restaurant.getItems().stream().filter(item->item.getId()==itemId).findFirst().orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"Item not found"));
    }

    public Combo findComboById(List<MenuItem> items,int comboId){
        MenuItem item =items.stream().filter(item1->item1.getId()==comboId).findFirst().orElse(null);
        if(item ==null)
            throw new RestaurantException(HttpStatus.NOT_FOUND,"Item not found");
        if(item instanceof Combo combo)
            return combo;

        throw  new RestaurantException(HttpStatus.NOT_FOUND,"item is not Combo");
    }

    public MenuItemResponse mapToMenuItemResponse(MenuItem menuItem){
        return menuItemMapper.toMenuItemResponse(menuItem);
    }

    public MenuItem mapToMenuItem(MenuItemRequest menuItemRequest){
        return menuItemMapper.toEntity(menuItemRequest);
    }



}
