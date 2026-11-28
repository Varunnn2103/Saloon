package com.varun.saloon.offering.controller;

import com.varun.saloon.offering.model.ServiceOffering;
import com.varun.saloon.offering.service.ServiceOfferingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/service-offering")
@RequiredArgsConstructor
public class ServiceOfferingController {

    private final ServiceOfferingService serviceOfferingService;

    @GetMapping("/saloon/{saloonid}")
    public ResponseEntity<Set<ServiceOffering>> getServiceBySaloonId(
            @PathVariable("saloonid") Long saloonId,
            @RequestParam(required = false) Long categoryId
    ) throws Exception {
        Set<ServiceOffering> serviceOfferings = serviceOfferingService.getAllServicesBySaloonId(saloonId, categoryId);
        return ResponseEntity.ok(serviceOfferings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceOffering> getServiceById(@PathVariable Long id) throws Exception {
        ServiceOffering serviceOffering = serviceOfferingService.getServiceById(id);
        return ResponseEntity.ok(serviceOffering);
    }

    @GetMapping("/list/{ids}")
    public ResponseEntity<Set<ServiceOffering>> getServicesByIds(@PathVariable Set<Long> ids) throws Exception {
        Set<ServiceOffering> serviceOfferings = serviceOfferingService.getServicesByIds(ids);
        return ResponseEntity.ok(serviceOfferings);
    }
}
