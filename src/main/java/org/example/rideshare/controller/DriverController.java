package org.example.rideshare.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.service.RideService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/driver")
public class DriverController {

    private final RideService rideService;

    public DriverController(RideService rideService) {
        this.rideService = rideService;
    }

    @GetMapping("/rides/requests")
    public ResponseEntity<List<RideResponse>> getPendingRequests(Authentication auth) {
        if (!hasRole(auth, "ROLE_DRIVER")) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(rideService.getAllRequestedRides());
    }

    @PostMapping("/rides/{rideId}/accept")
    public ResponseEntity<RideResponse> acceptRide(Authentication auth,
                                                   @PathVariable String rideId) {
        if (!hasRole(auth, "ROLE_DRIVER")) {
            return ResponseEntity.status(403).build();
        }
        String username = (String) auth.getPrincipal();
        return ResponseEntity.ok(rideService.acceptRide(username, rideId));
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
