package com.example.Assignment.Controller;

import com.example.Assignment.ServiceLayer.DeviceService;
import com.example.Assignment.models.Device;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/devices")
@CrossOrigin(origins = "*")
public class DeviceController {

    private final DeviceService service;

    public DeviceController(DeviceService service) {
        this.service = service;
    }

    // ✅ Create device (also creates N shelf positions in repo)
    @PostMapping
    public Map<String, Object> create(@RequestBody Device device) {
        return service.createDevice(device);
    }

    // ✅ Get all devices
    @GetMapping
    public List<Map<String, Object>> getAll() {
        return service.getAllDevices();
    }

    // ✅ Device summary page: device + shelfPositions + shelf per position (if attached)
    @GetMapping("/{id}")
    public Map<String, Object> getSummary(@PathVariable String id) {
        return service.getDeviceSummary(id);
    }

    // ✅ Update device
    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable String id, @RequestBody Device device) {
        return service.updateDevice(id, device);
    }

    // ✅ Soft delete device (should also soft delete shelf positions + shelves in repo logic)
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable String id) {
        return service.deleteDevice(id);
    }
}