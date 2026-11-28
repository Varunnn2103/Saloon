package com.Varun.Controller;

import com.Varun.DTO.CategoryDTO;
import com.Varun.DTO.SaloonDTO;
import com.Varun.DTO.ServiceDTO;
import com.Varun.Model.ServiceOffering;
import com.Varun.service.ServiceOfferingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/service-offering/saloon-owner")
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

        ServiceOffering serviceOfferings = serviceOfferingService
                .createService(saloonDTO, serviceDTO, categoryDTO,
                        Long.valueOf(authentication.getName()), isAdmin(authentication));
        return ResponseEntity.ok(serviceOfferings);
    }

    @PostMapping("/{id}")
    public ResponseEntity<ServiceOffering> updateService(
            @PathVariable Long id,
            @Valid @RequestBody ServiceOffering serviceOffering,
            Authentication authentication
    ) throws Exception {
        ServiceOffering serviceOfferings = serviceOfferingService
                .updateService(id, serviceOffering, Long.valueOf(authentication.getName()),
                        isAdmin(authentication));
        return ResponseEntity.ok(serviceOfferings);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
