package org.route.repository;

import org.route.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepo extends JpaRepository<Restaurant,Integer> {
    List<Restaurant> findByUsernameContainingIgnoreCaseOrItemsCuisineContainingIgnoreCase(String name, String cuisine);
    boolean existsByEmailIgnoreCase(String email);

    Optional<Restaurant> findByEmailIgnoreCase(String email);
}
