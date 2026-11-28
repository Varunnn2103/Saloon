package com.Varun.boooking.service.Client;

import com.Varun.boooking.service.DTO.SaloonDTO;
import com.Varun.boooking.service.DTO.ServiceDTO;

import java.util.List;
import java.util.Set;

public interface BookingReferenceClient {
    SaloonDTO getSaloon(Long saloonId);

    List<SaloonDTO> getSaloonsByOwner(Long ownerId);

    List<SaloonDTO> getAllSaloons();

    List<ServiceDTO> getServices(Set<Long> serviceIds);
}
