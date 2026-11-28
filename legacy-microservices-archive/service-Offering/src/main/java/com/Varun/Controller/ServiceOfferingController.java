package com.Varun.Controller;


import com.Varun.Model.ServiceOffering;
import com.Varun.service.ServiceOfferingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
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
        Set<ServiceOffering> serviceOfferings = serviceOfferingService.getAllServicesBySaloonId(saloonId,categoryId);
        return ResponseEntity.ok(serviceOfferings);
    }


    @GetMapping("/{id}")
    public ResponseEntity<ServiceOffering> getServiceById(
            @PathVariable Long id
    ) throws Exception {
        ServiceOffering serviceOfferings = serviceOfferingService.getServiceById(id);

        return ResponseEntity.ok(serviceOfferings);
    }


    @GetMapping("/list/{ids}")
    public ResponseEntity<Set<ServiceOffering>> getServicesByIds(
            @PathVariable Set<Long> ids
    ) throws Exception {
        Set<ServiceOffering> serviceOfferings = serviceOfferingService.getServicesByIds(ids);
        return ResponseEntity.ok(serviceOfferings);
    }
}
