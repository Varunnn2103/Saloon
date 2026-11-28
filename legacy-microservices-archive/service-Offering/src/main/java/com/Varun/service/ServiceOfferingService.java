package com.Varun.service;

import com.Varun.DTO.CategoryDTO;
import com.Varun.DTO.SaloonDTO;
import com.Varun.DTO.ServiceDTO;
import com.Varun.Model.ServiceOffering;

import java.util.List;
import java.util.Set;

public interface ServiceOfferingService {


    ServiceOffering createService(SaloonDTO saloonDTO, ServiceDTO serviceDTO, CategoryDTO categoryDTO,
                                  Long currentUserId, boolean admin);

    ServiceOffering updateService(Long serviceId, ServiceOffering service,
                                  Long currentUserId, boolean admin) throws Exception;

    Set<ServiceOffering> getAllServicesBySaloonId(Long saloonId,Long categoryId) throws Exception;

    Set<ServiceOffering> getServicesByIds(Set<Long> ids);

    ServiceOffering getServiceById(Long serviceId) throws Exception;

}
