package org.route.repository;

import org.route.model.Rider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RiderRepo extends JpaRepository<Rider, Integer> {
    boolean existsByEmailIgnoreCase(String email);

    Optional<Rider> findByEmailIgnoreCase(String userEmail);
}
