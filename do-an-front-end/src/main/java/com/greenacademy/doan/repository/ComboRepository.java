package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Combo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for the {@link Combo} entity.
 * Provides CRUD operations and custom finders for combos.
 */
@Repository
public interface ComboRepository extends JpaRepository<Combo, Integer> {

    /**
     * Finds an active combo by its unique code.
     * Spring Data JPA will automatically generate the query based on the method name.
     *
     * @param code The unique code of the combo to search for.
     * @return An Optional containing the Combo if found and active, otherwise empty.
     */
//    Optional<Combo> findByCodeAndIsActiveTrue(String code);

}