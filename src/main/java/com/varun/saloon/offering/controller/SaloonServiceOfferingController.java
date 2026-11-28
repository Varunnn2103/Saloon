package com.varun.saloon.offering.controller;

import com.varun.saloon.category.dto.CategoryDTO;
import com.varun.saloon.offering.dto.ServiceDTO;
import com.varun.saloon.offering.model.ServiceOffering;
import com.varun.saloon.offering.service.ServiceOfferingService;
import com.varun.saloon.saloon.dto.SaloonDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/service-offering/saloon-owner")
@RequiredArgsConstructor
public class SaloonServiceOfferingController {

    private final ServiceOfferingService serviceOfferingService;

    @PostMapping
    public ResponseEntity<ServiceOffering> createService(
            @Valid @RequestBody ServiceDTO serviceDTO,
            Authentication authentication
    ) {
        SaloonDTO saloonDTO = new SaloonDTO();
        saloonDTO.setId(serviceDTO.getSaloonId());

        CategoryDTO categoryDTO = new CategoryDTO();
        categoryDTO.setId(serviceDTO.getCategory());

        ServiceOffering serviceOffering = serviceOfferingService.createService(
                saloonDTO,
                serviceDTO,
                categoryDTO,
                Long.valueOf(authentication.getName()),
                isAdmin(authentication)
        );
        return ResponseEntity.ok(serviceOffering);
    }

    @PostMapping("/{id}")
    public ResponseEntity<ServiceOffering> updateService(
            @PathVariable Long id,
            @Valid @RequestBody ServiceOffering serviceOffering,
            Authentication authentication
    ) throws Exception {
        ServiceOffering updated = serviceOfferingService.updateService(
                id,
                serviceOffering,
                Long.valueOf(authentication.getName()),
                isAdmin(authentication)
        );
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteService(
            @PathVariable Long id,
            Authentication authentication
    ) throws Exception {
        serviceOfferingService.deleteService(id, Long.valueOf(authentication.getName()), isAdmin(authentication));
        return ResponseEntity.ok("Service deleted successfully");
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
