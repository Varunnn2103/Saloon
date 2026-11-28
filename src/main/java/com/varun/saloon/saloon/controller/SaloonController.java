package com.varun.saloon.saloon.controller;

import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.saloon.dto.SaloonSettingsDTO;
import com.varun.saloon.saloon.mapper.SaloonMapper;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.saloon.service.SaloonService;
import com.varun.saloon.user.dto.UserDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/saloons")
@RequiredArgsConstructor
public class SaloonController {

    private final SaloonService saloonService;

    @PostMapping
    public ResponseEntity<SaloonDTO> createSaloon(
            @Valid @RequestBody SaloonDTO saloonDTO,
            Authentication authentication) {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(Long.valueOf(authentication.getName()));
        Saloon saloon = saloonService.createSaloon(saloonDTO, userDTO);
        return ResponseEntity.ok(SaloonMapper.mapToDTO(saloon));
    }

    @PatchMapping("/{saloonId}")
    public ResponseEntity<SaloonDTO> updateSaloon(
            @PathVariable Long saloonId,
            @Valid @RequestBody SaloonDTO saloonDTO,
            Authentication authentication) throws Exception {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(Long.valueOf(authentication.getName()));
        Saloon saloon = saloonService.updateSaloon(saloonDTO, userDTO, saloonId, isAdmin(authentication));
        return ResponseEntity.ok(SaloonMapper.mapToDTO(saloon));
    }

    @PatchMapping("/{saloonId}/settings")
    public ResponseEntity<SaloonDTO> updateSettings(
            @PathVariable Long saloonId,
            @Valid @RequestBody SaloonSettingsDTO request,
            Authentication authentication
    ) throws Exception {
        UserDTO user = new UserDTO();
        user.setId(Long.valueOf(authentication.getName()));
        Saloon updated = saloonService.updateSettings(request, user, saloonId, isAdmin(authentication));
        return ResponseEntity.ok(SaloonMapper.mapToDTO(updated));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<SaloonDTO>> getMine(Authentication authentication) {
        Long userId = Long.valueOf(authentication.getName());
        List<Saloon> saloons;
        if (isAdmin(authentication)) {
            saloons = saloonService.getAllSaloons();
        } else {
            saloons = saloonService.getActiveSaloonsByOwnerId(userId);
        }
        return ResponseEntity.ok(saloons.stream().map(SaloonMapper::mapToDTO).toList());
    }

    @GetMapping
    public ResponseEntity<?> getSaloons(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        if (page != null && size != null) {
            Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100));
            Page<SaloonDTO> saloonPage = saloonService.getSaloons(pageable).map(SaloonMapper::mapToDTO);
            return ResponseEntity.ok(saloonPage);
        }
        List<Saloon> saloons = saloonService.getAllSaloons();
        List<SaloonDTO> saloonDTOs = saloons.stream().map(SaloonMapper::mapToDTO).toList();
        return ResponseEntity.ok(saloonDTOs);
    }

    @GetMapping("/{saloonId}")
    public ResponseEntity<SaloonDTO> getSaloonById(@PathVariable Long saloonId) throws Exception {
        Saloon saloon = saloonService.getSaloonById(saloonId);
        return ResponseEntity.ok(SaloonMapper.mapToDTO(saloon));
    }

    @GetMapping("/search")
    public ResponseEntity<List<SaloonDTO>> searchSaloons(@RequestParam("city") String city) {
        List<Saloon> saloons = saloonService.searchSaloonsByCity(city);
        List<SaloonDTO> saloonDTOs = saloons.stream().map(SaloonMapper::mapToDTO).toList();
        return ResponseEntity.ok(saloonDTOs);
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<SaloonDTO>> getSaloonByOwnerId(@PathVariable("ownerId") Long ownerId) {
        List<Saloon> saloons = saloonService.getSaloonByOwnerId(ownerId);
        List<SaloonDTO> saloonDTOs = saloons.stream().map(SaloonMapper::mapToDTO).toList();
        return ResponseEntity.ok(saloonDTOs);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }
}
