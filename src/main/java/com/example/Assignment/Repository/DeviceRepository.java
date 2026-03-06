package com.example.Assignment.Repository;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.Result;
import org.neo4j.driver.Values;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class DeviceRepository {

    private final Driver driver;

    public DeviceRepository(Driver driver) {
        this.driver = driver;
    }

    // ✅ CREATE Device + auto create N shelf positions
    public Map<String, Object> createDevice(com.example.Assignment.models.Device device) {
        String cypher =
                "CREATE (d:Device { " +
                        "id: randomUUID(), " +
                        "deviceName: $deviceName, " +
                        "partNumber: $partNumber, " +
                        "buildingName: $buildingName, " +
                        "deviceType: $deviceType, " +
                        "numberOfShelfPositions: $n, " +
                        "deleted: false, " +
                        "createdAt: datetime() " +
                        "}) " +
                        "WITH d " +
                        "UNWIND range(1, $n) AS pos " +
                        "CREATE (sp:ShelfPosition { " +
                        "id: randomUUID(), " +
                        "positionNumber: pos, " +
                        "deleted: false, " +
                        "createdAt: datetime() " +
                        "}) " +
                        "CREATE (d)-[:HAS]->(sp) " +
                        "RETURN d";

        try (Session session = driver.session()) {
            return session.executeWrite(tx -> {
                Result result = tx.run(cypher, Values.parameters(
                        "deviceName", device.getDeviceName(),
                        "partNumber", device.getPartNumber(),
                        "buildingName", device.getBuildingName(),
                        "deviceType", device.getDeviceType(),
                        "n", device.getNumberOfShelfPositions()
                ));

                if (!result.hasNext()) return Map.of();

                org.neo4j.driver.Record record = result.next();
                Map<String, Object> d = record.get("d").asMap();
                return d;
            });
        }
    }

    // ✅ GET ALL DEVICES (not deleted)
    public List<Map<String, Object>> getAllDevices() {
        String cypher =
                "MATCH (d:Device) " +
                        "WHERE coalesce(d.deleted,false) = false " +
                        "RETURN d ORDER BY d.createdAt DESC";

        try (Session session = driver.session()) {
            return session.executeRead(tx -> {
                Result result = tx.run(cypher);
                List<Map<String, Object>> list = new ArrayList<>();
                while (result.hasNext()) {
                    org.neo4j.driver.Record r = result.next();
                    list.add(r.get("d").asMap());
                }
                return list;
            });
        }
    }

    // ✅ DEVICE SUMMARY: device + shelfPositions + attached shelf (if exists)
    public Optional<Map<String, Object>> findDeviceSummary(String deviceId) {
        String cypher =
                "MATCH (d:Device {id: $id}) " +
                        "WHERE coalesce(d.deleted,false) = false " +
                        "OPTIONAL MATCH (d)-[:HAS]->(sp:ShelfPosition) " +
                        "WHERE coalesce(sp.deleted,false) = false " +
                        "OPTIONAL MATCH (sp)-[:HAS]->(s:Shelf) " +
                        "WHERE coalesce(s.deleted,false) = false " +
                        "WITH d, sp, s " +
                        "ORDER BY sp.positionNumber ASC " +
                        "RETURN d AS device, " +
                        "collect({ " +
                        "id: sp.id, " +
                        "positionNumber: sp.positionNumber, " +
                        "deleted: sp.deleted, " +
                        "createdAt: sp.createdAt, " +
                        "shelf: CASE WHEN s IS NULL THEN null ELSE { " +
                        "id: s.id, " +
                        "shelfName: s.shelfName, " +
                        "partNumber: s.partNumber, " +
                        "deleted: s.deleted, " +
                        "createdAt: s.createdAt " +
                        "} END " +
                        "}) AS shelfPositions";

        try (Session session = driver.session()) {
            Map<String, Object> out = session.executeRead(tx -> {
                Result result = tx.run(cypher, Values.parameters("id", deviceId));
                if (!result.hasNext()) return null;

                org.neo4j.driver.Record r = result.next();
                Map<String, Object> device = r.get("device").asMap();
                List<Object> shelfPositions = r.get("shelfPositions").asList();

                Map<String, Object> summary = new HashMap<>();
                summary.put("device", device);
                summary.put("shelfPositions", shelfPositions);
                return summary;
            });

            return Optional.ofNullable(out);
        }
    }

    // ✅ UPDATE Device (only fields, does not recreate shelf positions)
    // ✅ UPDATE Device (fields + can INCREASE shelf positions)
    public Optional<Map<String, Object>> updateDevice(String id, com.example.Assignment.models.Device device) {

        String cypher = """
        MATCH (d:Device {id:$id})
        WHERE coalesce(d.deleted,false) = false
        
        // existing count
        WITH d, coalesce(d.numberOfShelfPositions,0) AS oldCount
        
        // new count from request (if null, keep old)
        WITH d, oldCount, coalesce($newCount, oldCount) AS newCount
        
        // update device fields + count
        SET d.deviceName = $deviceName,
            d.partNumber = $partNumber,
            d.buildingName = $buildingName,
            d.deviceType = $deviceType,
            d.numberOfShelfPositions = newCount
        
        // create extra shelf positions only if increasing
        WITH d, oldCount, newCount
        FOREACH (pos IN CASE WHEN newCount > oldCount THEN range(oldCount + 1, newCount) ELSE [] END |
          CREATE (sp:ShelfPosition {
            id: randomUUID(),
            positionNumber: pos,
            deleted: false,
            createdAt: datetime()
          })
          CREATE (d)-[:HAS]->(sp)
        )
        
        RETURN d
        """;

        try (Session session = driver.session()) {
            Map<String, Object> updated = session.executeWrite(tx -> {
                Result result = tx.run(cypher, Values.parameters(
                        "id", id,
                        "deviceName", device.getDeviceName(),
                        "partNumber", device.getPartNumber(),
                        "buildingName", device.getBuildingName(),
                        "deviceType", device.getDeviceType(),
                        "newCount", device.getNumberOfShelfPositions()
                ));

                if (!result.hasNext()) return null;
                return result.next().get("d").asMap();
            });

            return Optional.ofNullable(updated);
        }
    }

    // ✅ SOFT DELETE device + shelf positions + shelves (free up)
    public Optional<Map<String, Object>> softDeleteDevice(String id) {
        String cypher =
                "MATCH (d:Device {id: $id}) " +
                        "WHERE coalesce(d.deleted,false) = false " +
                        "OPTIONAL MATCH (d)-[:HAS]->(sp:ShelfPosition) " +
                        "OPTIONAL MATCH (sp)-[:HAS]->(s:Shelf) " +
                        "SET d.deleted = true, d.deletedAt = datetime() " +
                        "FOREACH (_ IN CASE WHEN sp IS NULL THEN [] ELSE [1] END | " +
                        "SET sp.deleted = true, sp.deletedAt = datetime() ) " +
                        "FOREACH (_ IN CASE WHEN s IS NULL THEN [] ELSE [1] END | " +
                        "SET s.deleted = true, s.deletedAt = datetime() ) " +
                        "RETURN d";

        try (Session session = driver.session()) {
            Map<String, Object> deleted = session.executeWrite(tx -> {
                Result result = tx.run(cypher, Values.parameters("id", id));
                if (!result.hasNext()) return null;
                return result.next().get("d").asMap();
            });

            return Optional.ofNullable(deleted);
        }
    }
}