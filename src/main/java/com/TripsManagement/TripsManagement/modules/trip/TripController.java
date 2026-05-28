package com.TripsManagement.TripsManagement.modules.trip;

import com.TripsManagement.TripsManagement.common.ApiResponse;
import com.TripsManagement.TripsManagement.common.enums.TripStatusEnum;
import com.TripsManagement.TripsManagement.security.SecurityUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
@Tag(name = "Trips", description = "Trip loan management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class TripController {

    private final TripService tripService;

    @PostMapping
    @Operation(summary = "Create a new trip loan")
    public ResponseEntity<ApiResponse<TripResponseDto>> createTrip(
            @Valid @RequestBody CreateTripRequest request,
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        TripResponseDto trip = tripService.createTrip(request, principal.getId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(trip, "Trip created successfully"));
    }

    @GetMapping
    @Operation(summary = "Get all trips (paginated)")
    public ResponseEntity<ApiResponse<Page<TripResponseDto>>> getAllTrips(Pageable pageable) {
        Page<TripResponseDto> trips = tripService.getAllTrips(pageable);
        return ResponseEntity.ok(ApiResponse.success(trips, "Trips retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get trip by ID")
    public ResponseEntity<ApiResponse<TripResponseDto>> getTripById(@PathVariable UUID id) {
        TripResponseDto trip = tripService.getTripById(id);
        return ResponseEntity.ok(ApiResponse.success(trip, "Trip retrieved successfully"));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get trips by status")
    public ResponseEntity<ApiResponse<List<TripResponseDto>>> getTripsByStatus(
            @PathVariable TripStatusEnum status
    ) {
        List<TripResponseDto> trips = tripService.getTripsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(trips, "Trips retrieved successfully"));
    }

    @PutMapping("/{id}/approve")
    @Operation(summary = "Approve a trip loan")
    public ResponseEntity<ApiResponse<TripResponseDto>> approveTrip(
            @PathVariable UUID id,
            @Valid @RequestBody TripDecisionRequest request,
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        TripResponseDto trip = tripService.approveTrip(id, request, principal.getId());
        return ResponseEntity.ok(ApiResponse.success(trip, "Trip approved successfully"));
    }

    @PutMapping("/{id}/reject")
    @Operation(summary = "Reject a trip loan")
    public ResponseEntity<ApiResponse<TripResponseDto>> rejectTrip(
            @PathVariable UUID id,
            @Valid @RequestBody TripDecisionRequest request,
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        TripResponseDto trip = tripService.rejectTrip(id, request, principal.getId());
        return ResponseEntity.ok(ApiResponse.success(trip, "Trip rejected successfully"));
    }

    @PostMapping("/{tripId}/assign/{userId}")
    @Operation(summary = "Assign user to trip")
    public ResponseEntity<ApiResponse<Void>> assignUserToTrip(
            @PathVariable UUID tripId,
            @PathVariable UUID userId
    ) {
        tripService.assignUserToTrip(tripId, userId);
        return ResponseEntity.ok(ApiResponse.success(null, "User assigned to trip successfully"));
    }
}
