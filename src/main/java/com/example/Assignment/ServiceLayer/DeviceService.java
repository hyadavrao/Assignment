package com.example.Assignment.ServiceLayer;

import com.example.Assignment.ExceptionLayer.AppException;
import com.example.Assignment.Repository.DeviceRepository;
import com.example.Assignment.models.Device;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    // ✅ CREATE
    public Map<String, Object> createDevice(Device device) {
        try {
            if (device == null) {
                throw new AppException("Device body is missing", HttpStatus.BAD_REQUEST);
            }

            // validations (beginner-friendly)
            if (isBlank(device.getDeviceName())) {
                throw new AppException("deviceName is required", HttpStatus.BAD_REQUEST);
            }
            if (isBlank(device.getPartNumber())) {
                throw new AppException("partNumber is required", HttpStatus.BAD_REQUEST);
            }
            if (isBlank(device.getBuildingName())) {
                throw new AppException("buildingName is required", HttpStatus.BAD_REQUEST);
            }
            if (isBlank(device.getDeviceType())) {
                throw new AppException("deviceType is required", HttpStatus.BAD_REQUEST);
            }
            if (device.getNumberOfShelfPositions() <= 0) {
                throw new AppException("numberOfShelfPositions must be > 0", HttpStatus.BAD_REQUEST);
            }

            // ✅ calls repo that uses Neo4j DRIVER
            return deviceRepository.createDevice(device);

        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Failed to create device: " + e.toString(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ✅ READ ALL
    public List<Map<String, Object>> getAllDevices() {
        try {
            return deviceRepository.getAllDevices();
        } catch (Exception e) {
            throw new AppException("Failed to fetch devices: " + e.toString(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ✅ SUMMARY (device + shelfPositions + shelves)
    public Map<String, Object> getDeviceSummary(String id) {
        try {
            if (isBlank(id)) {
                throw new AppException("Device id is required", HttpStatus.BAD_REQUEST);
            }

            return deviceRepository.findDeviceSummary(id)
                    .orElseThrow(() -> new AppException("Device not found: " + id, HttpStatus.NOT_FOUND));

        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Failed to fetch device summary: " + e.toString(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ✅ UPDATE
    public Map<String, Object> updateDevice(String id, Device device) {
        try {
            if (isBlank(id)) {
                throw new AppException("Device id is required", HttpStatus.BAD_REQUEST);
            }
            if (device == null) {
                throw new AppException("Device body is missing", HttpStatus.BAD_REQUEST);
            }

            return deviceRepository.updateDevice(id, device)
                    .orElseThrow(() -> new AppException("Device not found: " + id, HttpStatus.NOT_FOUND));

        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Failed to update device: " + e.toString(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ✅ DELETE (SOFT DELETE)
    public Map<String, Object> deleteDevice(String id) {
        try {
            if (isBlank(id)) {
                throw new AppException("Device id is required", HttpStatus.BAD_REQUEST);
            }

            return deviceRepository.softDeleteDevice(id)
                    .orElseThrow(() -> new AppException("Device not found: " + id, HttpStatus.NOT_FOUND));

        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Failed to delete device: " + e.toString(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    // ---------------- helpers ----------------
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}