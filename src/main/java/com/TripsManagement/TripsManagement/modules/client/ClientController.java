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
    public ApiResponse<Client> create(@RequestBody Client client) {
        return new ApiResponse<>(true, service.create(client), "Created");
    }

    @GetMapping
    public ApiResponse<List<Client>> getAll() {
        return new ApiResponse<>(true, service.getAll(), "List");
    }
}