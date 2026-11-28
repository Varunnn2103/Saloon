package com.varun.saloon.offering.service;

import com.varun.saloon.category.dto.CategoryDTO;
import com.varun.saloon.category.model.Category;
import com.varun.saloon.category.service.CategoryService;
import com.varun.saloon.offering.dto.ServiceDTO;
import com.varun.saloon.offering.model.ServiceOffering;
import com.varun.saloon.offering.repository.ServiceOfferingRepository;
import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.saloon.service.SaloonService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ServiceOfferingServiceImpl implements ServiceOfferingService {

    private final ServiceOfferingRepository serviceOfferingRepository;
    private final SaloonService saloonService;
    private final CategoryService categoryService;

    @Override
    @CacheEvict(value = "services", allEntries = true)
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
        Category category = getCategory(categoryId);

        if (category.getSaloonId() == null || !saloonId.equals(category.getSaloonId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Category " + categoryId + " does not belong to saloon " + saloonId);
        }
        return toSaloonDTO(saloon);
    }

    private void ensureOwner(SaloonDTO saloon, Long currentUserId, boolean admin) {
        if (!admin && !currentUserId.equals(saloon.getOwnerId())) {
            throw new AccessDeniedException("You can only manage services for your own saloons");
        }
    }

    private Saloon getSaloon(Long id) {
        try {
            return saloonService.getSaloonById(id);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Saloon not found: " + id, exception);
        }
    }

    private Category getCategory(Long id) {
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
    @CacheEvict(value = "services", allEntries = true)
    public ServiceOffering updateService(Long serviceId,
                                         ServiceOffering service,
                                         Long currentUserId,
                                         boolean admin) throws Exception {
        ServiceOffering existing = getServiceById(serviceId);
        ensureOwner(getSaloonDTO(existing.getSaloonId()), currentUserId, admin);

        if (service.getCategoryId() != null && !service.getCategoryId().equals(existing.getCategoryId())) {
            validateReferences(existing.getSaloonId(), service.getCategoryId());
            existing.setCategoryId(service.getCategoryId());
        }

        existing.setName(service.getName());
        existing.setDescription(service.getDescription());
        existing.setPrice(service.getPrice());
        existing.setDuration(service.getDuration());
        existing.setImage(service.getImage());
        return serviceOfferingRepository.save(existing);
    }

    @Override
    @CacheEvict(value = "services", allEntries = true)
    public void deleteService(Long serviceId, Long currentUserId, boolean admin) throws Exception {
        ServiceOffering existing = getServiceById(serviceId);
        ensureOwner(getSaloonDTO(existing.getSaloonId()), currentUserId, admin);
        serviceOfferingRepository.deleteById(serviceId);
    }

    private SaloonDTO getSaloonDTO(Long saloonId) {
        return toSaloonDTO(getSaloon(saloonId));
    }

    @Override
    @Cacheable(value = "services", key = "'saloon_' + #saloonId + '_' + (#categoryId != null ? #categoryId : 'all')")
    public Set<ServiceOffering> getAllServicesBySaloonId(Long saloonId, Long categoryId) {
        if (categoryId != null) {
            return serviceOfferingRepository.findBySaloonIdAndCategoryId(saloonId, categoryId);
        }
        return serviceOfferingRepository.findBySaloonId(saloonId);
    }

    @Override
    @Cacheable(value = "services", key = "#serviceId")
    public ServiceOffering getServiceById(Long serviceId) throws Exception {
        return serviceOfferingRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found: " + serviceId));
    }

    @Override
    public Set<ServiceOffering> getServicesByIds(Set<Long> ids) {
        List<ServiceOffering> list = serviceOfferingRepository.findAllById(ids);
        return new HashSet<>(list);
    }
}
