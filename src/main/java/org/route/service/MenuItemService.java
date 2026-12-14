package org.route.service;

import lombok.RequiredArgsConstructor;
import org.route.dto.restaurant.MenuItemRequest;
import org.route.dto.restaurant.MenuItemResponse;
import org.route.exception.RestaurantException;
import org.route.mapper.MenuItemMapper;
import org.route.model.Items.Combo;
import org.route.model.Items.MenuItem;
import org.route.repository.MenuItemRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MenuItemService {
    private final MenuItemRepo menuItemRepo;
    private final MenuItemMapper menuItemMapper;

    public void saveItem(MenuItem item){
        menuItemRepo.save(item);
    }

    public void deleteItem(MenuItem item){
        menuItemRepo.deleteById(item.getId());
    }

    public MenuItem findMenuItemById(int id){
        return menuItemRepo.findById(id).orElseThrow(()->new RestaurantException(HttpStatus.NOT_FOUND,"MenuItem not found"));
    }

    public Combo findComboById(int comboId, int restaurantId){
        MenuItem item =findMenuItemById(comboId);
        if(item.getRestaurant().getId()!=restaurantId)
            throw new RestaurantException(HttpStatus.FORBIDDEN,"item is not belong to restaurant");
        if(item instanceof Combo combo)
            return combo;
        throw new RestaurantException(HttpStatus.NOT_FOUND,"item is not Combo");
    }

    public MenuItemResponse mapToMenuItemResponse(MenuItem menuItem){
        return menuItemMapper.toMenuItemResponse(menuItem);
    }

    public MenuItem mapToMenuItem(MenuItemRequest menuItemRequest){
        return menuItemMapper.toEntity(menuItemRequest);
    }



}
