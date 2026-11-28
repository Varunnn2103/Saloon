package com.varun.Repository;

import com.varun.Model.Saloon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaloonRepository extends JpaRepository<Saloon,Long> {

    List<Saloon> findByOwnerId(Long ownerId);

    List<Saloon> findByOwnerIdAndIsActiveTrue(Long ownerId);

    @Query("SELECT s FROM Saloon s WHERE" +
            " (LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR" +
            " LOWER(s.city) LIKE LOWER(CONCAT('%', :keyword, '%')) OR" +
            " LOWER(s.address) LIKE LOWER(CONCAT('%', :keyword, '%')))"
                                        )
    List<Saloon> searchSaloons(@Param("keyword") String keyword);


}
