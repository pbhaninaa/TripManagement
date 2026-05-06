package com.TripsManagement.TripsManagement.modules.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository repo;

    public Client create(Client client) {
        return repo.save(client);
    }

    public List<Client> getAll() {
        return repo.findAll();
    }
}