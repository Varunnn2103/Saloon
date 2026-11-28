package com.Varun.boooking.service.Client;

import com.Varun.Model.ServiceOffering;
import com.Varun.boooking.service.DTO.SaloonDTO;
import com.Varun.boooking.service.DTO.ServiceDTO;
import com.Varun.service.ServiceOfferingService;
import com.varun.Model.Saloon;
import com.varun.Service.SaloonService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Component
public class BookingReferenceAdapter implements BookingReferenceClient {
    private final SaloonService saloonService;
    private final ServiceOfferingService serviceOfferingService;

    public BookingReferenceAdapter(SaloonService saloonService,
                                   ServiceOfferingService serviceOfferingService) {
        this.saloonService = saloonService;
        this.serviceOfferingService = serviceOfferingService;
    }

    @Override
    public SaloonDTO getSaloon(Long saloonId) {
        try {
            return toSaloonDTO(saloonService.getSaloonById(saloonId));
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Saloon not found: " + saloonId, exception);
        }
    }

    @Override
    public List<SaloonDTO> getSaloonsByOwner(Long ownerId) {
        return saloonService.getSaloonByOwnerId(ownerId).stream().map(this::toSaloonDTO).toList();
    }

    @Override
    public List<SaloonDTO> getAllSaloons() {
        return saloonService.getAllSaloons().stream().map(this::toSaloonDTO).toList();
    }

    @Override
    public List<ServiceDTO> getServices(Set<Long> serviceIds) {
        return serviceOfferingService.getServicesByIds(serviceIds).stream().map(this::toServiceDTO).toList();
    }

    private SaloonDTO toSaloonDTO(Saloon saloon) {
        SaloonDTO dto = new SaloonDTO();
        dto.setId(saloon.getId());
        dto.setName(saloon.getName());
        dto.setImages(saloon.getImages());
        dto.setAddress(saloon.getAddress());
        dto.setPhoneNumber(saloon.getPhoneNumber());
        dto.setEmail(saloon.getEmail());
        dto.setCity(saloon.getCity());
        dto.setOpenTime(saloon.getOpenTime());
        dto.setCloseTime(saloon.getCloseTime());
        dto.setIsActive(saloon.isActive());
        dto.setOwnerId(saloon.getOwnerId());
        return dto;
    }

    private ServiceDTO toServiceDTO(ServiceOffering service) {
        ServiceDTO dto = new ServiceDTO();
        dto.setId(service.getId());
        dto.setName(service.getName());
        dto.setDescription(service.getDescription());
        dto.setPrice(service.getPrice());
        dto.setDuration(service.getDuration());
        dto.setSaloonId(service.getSaloonId());
        dto.setCategory(service.getCategoryId());
        dto.setImage(service.getImage());
        return dto;
    }
}
