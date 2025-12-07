package org.example.rideshare.service;

import org.springframework.stereotype.Service;

import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.exception.NotFoundException;
import org.example.rideshare.model.Ride;
import org.example.rideshare.repository.RideRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {

    private final RideRepository rideRepository;

    public RideService(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    public RideResponse createRide(String userId, CreateRideRequest req) {
        Ride ride = new Ride(userId, req.getPickupLocation(), req.getDropLocation(), "REQUESTED");
        Ride saved = rideRepository.save(ride);
        return toDto(saved);
    }

    public List<RideResponse> getUserRides(String userId) {
        return rideRepository.findByUserId(userId).stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<RideResponse> getAllRequestedRides() {
        return rideRepository.findByStatus("REQUESTED").stream().map(this::toDto).collect(Collectors.toList());
    }

    public RideResponse acceptRide(String driverId, String rideId) {
        Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new NotFoundException("ride not found"));
        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new BadRequestException("ride must be requested to accept");
        }
        ride.setDriverId(driverId);
        ride.setStatus("ACCEPTED");
        rideRepository.save(ride);
        return toDto(ride);
    }

    public RideResponse completeRide(String actorId, String rideId) {
        Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new NotFoundException("ride not found"));
        if (!"ACCEPTED".equals(ride.getStatus())) {
            throw new BadRequestException("ride must be accepted to complete");
        }
        boolean isParticipant = actorId.equals(ride.getUserId()) || actorId.equals(ride.getDriverId());
        if (!isParticipant) {
            throw new BadRequestException("only ride participants can complete the ride");
        }
        ride.setStatus("COMPLETED");
        rideRepository.save(ride);
        return toDto(ride);
    }

    private RideResponse toDto(Ride ride) {
        RideResponse response = new RideResponse();
        response.setId(ride.getId());
        response.setUserId(ride.getUserId());
        response.setDriverId(ride.getDriverId());
        response.setPickupLocation(ride.getPickupLocation());
        response.setDropLocation(ride.getDropLocation());
        response.setStatus(ride.getStatus());
        response.setCreatedAt(ride.getCreatedAt());
        return response;
    }
}
