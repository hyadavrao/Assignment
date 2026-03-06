package com.example.Assignment.ServiceLayer;

import com.example.Assignment.Repository.ShelfPositionRepository;
import com.example.Assignment.models.ShelfPosition;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ShelfPositionService {

    private final ShelfPositionRepository repo;

    public ShelfPositionService(ShelfPositionRepository repo) {

        this.repo = repo;
    }

    public Map<String, Object> getById(String id) {

        return repo.getShelfPositionById(id);
    }

    public void update(String id, ShelfPosition sp) {

        repo.updateShelfPosition(id, sp);
    }

    public void delete(String id) {

        repo.softDeleteShelfPosition(id);
    }
}