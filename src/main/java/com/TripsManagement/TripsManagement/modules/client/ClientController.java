package com.TripsManagement.TripsManagement.modules.client;

import com.TripsManagement.TripsManagement.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService service;

    @PostMapping
    public ApiResponse<ClientEntity> create(@RequestBody ClientEntity client) {
        return new ApiResponse<>(true, service.registerClient(client), "Created");
    }

    @GetMapping
    public ApiResponse<List<ClientEntity>> getAll() {
        return new ApiResponse<>(true, service.getAll(), "List");
    }
}