package com.example.Assignment.Controller;

import com.example.Assignment.ServiceLayer.ShelfPositionService;
import com.example.Assignment.models.ShelfPosition;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/shelf-positions")
@CrossOrigin(origins = "*")
public class ShelfPositionController {

    private final ShelfPositionService service;

    public ShelfPositionController(ShelfPositionService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable String id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public void update(@PathVariable String id, @RequestBody ShelfPosition sp) {
        service.update(id, sp);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}