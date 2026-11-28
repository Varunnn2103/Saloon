package com.varun.saloon.offering.repository;

import com.varun.saloon.offering.model.ServiceOffering;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long> {

    Set<ServiceOffering> findBySaloonId(Long saloonId);

    Set<ServiceOffering> findBySaloonIdAndCategoryId(Long saloonId, Long categoryId);
}
