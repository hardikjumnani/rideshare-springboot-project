package org.example.rideshare.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.service.RideService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    @PostMapping("/rides")
    public ResponseEntity<RideResponse> createRide(Authentication auth,
                                                   @Valid @RequestBody CreateRideRequest request) {
        if (!hasRole(auth, "ROLE_USER")) {
            return ResponseEntity.status(403).build();
        }
        String username = (String) auth.getPrincipal();
        return ResponseEntity.ok(rideService.createRide(username, request));
    }

    @PostMapping("/rides/{rideId}/complete")
    public ResponseEntity<RideResponse> completeRide(Authentication auth,
                                                     @PathVariable String rideId) {
        String username = (String) auth.getPrincipal();
        return ResponseEntity.ok(rideService.completeRide(username, rideId));
    }

    @GetMapping("/user/rides")
    public ResponseEntity<List<RideResponse>> getMyRides(Authentication auth) {
        if (!hasRole(auth, "ROLE_USER")) {
            return ResponseEntity.status(403).build();
        }
        String username = (String) auth.getPrincipal();
        return ResponseEntity.ok(rideService.getUserRides(username));
    }

    private boolean hasRole(Authentication auth, String role) {
        if (auth == null) {
            return false;
        }
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (role.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
