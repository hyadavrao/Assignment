package com.example.Assignment.ServiceLayer;

import com.example.Assignment.ExceptionLayer.AppException;
import com.example.Assignment.Repository.ShelfRepository;
import com.example.Assignment.models.Shelf;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ShelfService {

    private final ShelfRepository repo;

    public ShelfService(ShelfRepository repo) {
        this.repo = repo;
    }

    public Map<String, Object> addShelfToShelfPosition(String shelfPositionId, Shelf shelf) {
        if (shelf.getShelfName() == null || shelf.getShelfName().isBlank())
            throw new AppException("shelfName is required", HttpStatus.BAD_REQUEST);

        if (shelf.getPartNumber() == null || shelf.getPartNumber().isBlank())
            throw new AppException("partNumber is required", HttpStatus.BAD_REQUEST);

        String shelfId = repo.addShelfToShelfPosition(shelfPositionId, shelf);
        return Map.of("message", "Shelf created & attached", "id", shelfId);
    }

    public List<Map<String, Object>> getAllShelves() {

        return repo.getAllShelves();
    }

    public Map<String, Object> getShelfById(String id) {

        return repo.getShelfById(id);
    }

    public Map<String, Object> updateShelf(String id, Shelf shelf) {
        repo.updateShelf(id, shelf);
        return Map.of("message", "Shelf updated");
    }

    public Map<String, Object> deleteShelf(String id) {
        repo.softDeleteShelfAndFreePosition(id);
        return Map.of("message", "Shelf deleted (soft delete) and position freed");
    }
}