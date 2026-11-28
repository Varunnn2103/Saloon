package com.Varun.service.Impl;

import com.Varun.DTO.CategoryDTO;
import com.Varun.DTO.SaloonDTO;
import com.Varun.DTO.ServiceDTO;
import com.Varun.Model.ServiceOffering;
import com.Varun.Repository.ServiceOfferingRepository;
import com.Varun.Service.categoryService;
import com.Varun.service.ServiceOfferingService;
import com.varun.Model.Saloon;
import com.varun.Service.SaloonService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class ServiceOfferingImpl implements ServiceOfferingService {

    private final ServiceOfferingRepository serviceOfferingRepository;
    private final SaloonService saloonService;
    private final categoryService categoryService;

    public ServiceOfferingImpl(ServiceOfferingRepository serviceOfferingRepository,
                               SaloonService saloonService, categoryService categoryService) {
        this.serviceOfferingRepository = serviceOfferingRepository;
        this.saloonService = saloonService;
        this.categoryService = categoryService;
    }

    @Override
    public ServiceOffering createService(SaloonDTO saloonDTO,
                                         ServiceDTO serviceDTO,
                                         CategoryDTO categoryDTO,
                                         Long currentUserId,
                                         boolean admin) {
        SaloonDTO saloon = validateReferences(saloonDTO.getId(), categoryDTO.getId());
        ensureOwner(saloon, currentUserId, admin);

        ServiceOffering serviceOffering = new ServiceOffering();
        serviceOffering.setName(serviceDTO.getName());
        serviceOffering.setDescription(serviceDTO.getDescription());
        serviceOffering.setPrice(serviceDTO.getPrice());
        serviceOffering.setDuration(serviceDTO.getDuration());
        serviceOffering.setCategoryId(categoryDTO.getId());
        serviceOffering.setSaloonId(saloonDTO.getId());
        serviceOffering.setImage(serviceDTO.getImage());
        return serviceOfferingRepository.save(serviceOffering);
    }

    private SaloonDTO validateReferences(Long saloonId, Long categoryId) {
        if (saloonId == null || saloonId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid saloonId is required");
        }
        if (categoryId == null || categoryId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid categoryId is required");
        }

        Saloon saloon = getSaloon(saloonId);
        com.Varun.Model.Category category = getCategory(categoryId);

        if (category.getSaloonId() == null || !saloonId.equals(category.getSaloonId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Category " + categoryId + " does not belong to saloon " + saloonId);
        }
        return toSaloonDTO(saloon);
    }

    private void ensureOwner(SaloonDTO saloon, Long currentUserId, boolean admin) {
        if (!admin && !currentUserId.equals(saloon.getOwnerId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can only manage services for your own saloons");
        }
    }

    private Saloon getSaloon(Long id) {
        try {
            return saloonService.getSaloonById(id);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Saloon not found: " + id, exception);
        }
    }

    private com.Varun.Model.Category getCategory(Long id) {
        try {
            return categoryService.getCategoryById(id);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found: " + id, exception);
        }
    }

    private SaloonDTO toSaloonDTO(Saloon saloon) {
        SaloonDTO dto = new SaloonDTO();
        dto.setId(saloon.getId());
        dto.setOwnerId(saloon.getOwnerId());
        return dto;
    }

    @Override
    public ServiceOffering updateService(Long serviceId,
                                         ServiceOffering service,
                                         Long currentUserId,
                                         boolean admin) throws Exception {

        ServiceOffering serviceOffering = serviceOfferingRepository
                .findById(serviceId).orElse(null);
        if(serviceOffering==null){
            throw new Exception("Service not found with id: " + serviceId);
        }
        SaloonDTO saloon = toSaloonDTO(getSaloon(serviceOffering.getSaloonId()));
        ensureOwner(saloon, currentUserId, admin);
        serviceOffering.setName(service.getName());
        serviceOffering.setDescription(service.getDescription());
        serviceOffering.setPrice(service.getPrice());
        serviceOffering.setDuration(service.getDuration());
        serviceOffering.setImage(service.getImage());

        return serviceOfferingRepository.save(serviceOffering);
    }

    @Override
    public Set<ServiceOffering> getAllServicesBySaloonId(Long saloonId,Long categoryId) {

        Set<ServiceOffering> services = serviceOfferingRepository.findBySaloonId(saloonId);
        if(categoryId != null){
            services = services.stream().filter(service -> service.getCategoryId() != null &&
            service.getCategoryId().equals(categoryId)).collect(Collectors.toSet());
        }
        return services;
    }

    @Override
    public Set<ServiceOffering> getServicesByIds(Set<Long> ids) {
        List<ServiceOffering>services =  serviceOfferingRepository.findAllById(ids);
        return new HashSet<>(services);
    }

    @Override
    public ServiceOffering getServiceById(Long id) throws Exception {
        ServiceOffering serviceOffering = serviceOfferingRepository
                .findById(id).orElse(null);
        if(serviceOffering==null){
            throw new Exception("Service not found with id: " + id);
        }
        return serviceOffering;
    }
}
