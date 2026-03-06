package com.example.Assignment.Controller;

import com.example.Assignment.ServiceLayer.ShelfService;
import com.example.Assignment.models.Shelf;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/shelves")
@CrossOrigin(origins = "*")
public class ShelfController {

    private final ShelfService service;

    public ShelfController(ShelfService service) {
        this.service = service;
    }

    // Add shelf to a shelf position
    @PostMapping("/attach/{shelfPositionId}")
    public Map<String, Object> addShelf(@PathVariable String shelfPositionId, @RequestBody Shelf shelf) {
        return service.addShelfToShelfPosition(shelfPositionId, shelf);
    }

    @GetMapping
    public List<Map<String, Object>> getAll() {
        return service.getAllShelves();
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable String id) {
        return service.getShelfById(id);
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable String id, @RequestBody Shelf shelf) {
        return service.updateShelf(id, shelf);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable String id) {
        return service.deleteShelf(id);
    }

}