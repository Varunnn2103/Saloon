package com.varun.saloon.offering.service;

import com.varun.saloon.category.dto.CategoryDTO;
import com.varun.saloon.offering.dto.ServiceDTO;
import com.varun.saloon.offering.model.ServiceOffering;
import com.varun.saloon.saloon.dto.SaloonDTO;

import java.util.Set;

public interface ServiceOfferingService {

    ServiceOffering createService(SaloonDTO saloonDTO,
                                  ServiceDTO serviceDTO,
                                  CategoryDTO categoryDTO,
                                  Long currentUserId,
                                  boolean admin);

    ServiceOffering updateService(Long serviceId,
                                  ServiceOffering service,
                                  Long currentUserId,
                                  boolean admin) throws Exception;

    Set<ServiceOffering> getAllServicesBySaloonId(Long saloonId, Long categoryId);

    Set<ServiceOffering> getServicesByIds(Set<Long> ids);

    ServiceOffering getServiceById(Long id) throws Exception;

    void deleteService(Long serviceId, Long currentUserId, boolean admin) throws Exception;
}
