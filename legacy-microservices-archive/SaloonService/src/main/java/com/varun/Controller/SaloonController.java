package com.varun.Controller;


import com.varun.Mapper.SaloonMapper;
import com.varun.Model.Saloon;
import com.varun.PayLoad.DTO.SaloonDTO;
import com.varun.PayLoad.DTO.SaloonSettingsDTO;
import com.varun.PayLoad.DTO.UserDTO;
import com.varun.Service.SaloonService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/saloons")
public class SaloonController {

    private final SaloonService saloonService;

    public SaloonController(SaloonService saloonService) {
        this.saloonService = saloonService;
    }

    @PostMapping
     public ResponseEntity<SaloonDTO> createSaloon(
             @Valid @RequestBody SaloonDTO saloonDTO,
             Authentication authentication){
          UserDTO userDTO = new UserDTO();
          userDTO.setId(Long.valueOf(authentication.getName()));
          Saloon saloon = saloonService.createSaloon(saloonDTO,userDTO);
         SaloonDTO saloonDTO1 = SaloonMapper.mapToDTO(saloon);
            return ResponseEntity.ok(saloonDTO1);
     }

    @PatchMapping("/{saloonId}")
    public ResponseEntity<SaloonDTO> updateSaloon(
            @PathVariable Long saloonId,
            @Valid @RequestBody SaloonDTO saloonDTO,
            Authentication authentication) throws Exception {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(Long.valueOf(authentication.getName()));
        Saloon saloon = saloonService.updateSaloon(saloonDTO,userDTO,saloonId,isAdmin(authentication));
        SaloonDTO saloonDTO1 = SaloonMapper.mapToDTO(saloon);
        return ResponseEntity.ok(saloonDTO1);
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
        Long ownerId = Long.valueOf(authentication.getName());
        List<SaloonDTO> saloons = saloonService.getActiveSaloonsByOwnerId(ownerId).stream()
                .map(SaloonMapper::mapToDTO).toList();
        return ResponseEntity.ok(saloons);
    }


    @GetMapping()
    public ResponseEntity<List<SaloonDTO>> getSaloons() {
        List<Saloon> saloon = saloonService.getAllSaloons();
        List<SaloonDTO> saloonDTO = saloon.stream().map(SaloonMapper::mapToDTO).toList();
        return ResponseEntity.ok(saloonDTO);
    }

    @GetMapping("/{saloonId}")
    public ResponseEntity<SaloonDTO> getSaloonById(
            @PathVariable Long saloonId
    ) throws Exception {

        Saloon saloon = saloonService.getSaloonById(saloonId);

        SaloonDTO saloonDTO = SaloonMapper.mapToDTO(saloon);
        return ResponseEntity.ok(saloonDTO);

    }

    @GetMapping("/search")
    public ResponseEntity<List<SaloonDTO>> searchSaloons(
            @RequestParam("city") String city
    ) {
        List<Saloon> saloon = saloonService.searchSaloonsByCity(city);
        List<SaloonDTO> saloonDTO = saloon.stream().map(SaloonMapper::mapToDTO).toList();
        return ResponseEntity.ok(saloonDTO);
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<SaloonDTO>> getSaloonByOwnerId(
            @PathVariable("ownerId") Long ownerId
    ) {
        List<Saloon> saloon = saloonService.getSaloonByOwnerId(ownerId);
        List<SaloonDTO> saloonDTOs = saloon.stream().map(SaloonMapper::mapToDTO).toList();
        return ResponseEntity.ok(saloonDTOs);

    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

}
