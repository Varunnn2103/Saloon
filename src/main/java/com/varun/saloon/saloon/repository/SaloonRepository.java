package com.varun.saloon.saloon.repository;

import com.varun.saloon.saloon.model.Saloon;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SaloonRepository extends JpaRepository<Saloon, Long> {

    List<Saloon> findByOwnerId(Long ownerId);

    List<Saloon> findByOwnerIdAndIsActiveTrue(Long ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Saloon s WHERE s.id = :id")
    Optional<Saloon> findByIdWithLock(@Param("id") Long id);

    @Query("SELECT s FROM Saloon s WHERE" +
            " (LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR" +
            " LOWER(s.city) LIKE LOWER(CONCAT('%', :keyword, '%')) OR" +
            " LOWER(s.address) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Saloon> searchSaloons(@Param("keyword") String keyword);
}
