package com.example.Assignment.Repository;

import com.example.Assignment.ExceptionLayer.AppException;
import com.example.Assignment.models.Shelf;
import org.neo4j.driver.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.*;

import static org.neo4j.driver.Values.parameters;

@Repository
public class ShelfRepository {

    private final Driver driver;

    public ShelfRepository(Driver driver) {
        this.driver = driver;
    }

    // Create shelf and attach to ShelfPosition (1-to-1)
    // If already attached shelf exists, throw error (beginner friendly)
    public String addShelfToShelfPosition(String shelfPositionId, Shelf shelf) {
        try (Session session = driver.session()) {
            return session.writeTransaction(tx -> {

                // check shelf position exists + not deleted
                Result spCheck = tx.run("""
                        MATCH (sp:ShelfPosition {id:$spId})
                        WHERE sp.deleted=false
                        RETURN sp
                        """, parameters("spId", shelfPositionId));

                if (!spCheck.hasNext()) {
                    throw new AppException("ShelfPosition not found: " + shelfPositionId, HttpStatus.NOT_FOUND);
                }

                // check if shelf already attached
                Result shelfCheck = tx.run("""
                        MATCH (sp:ShelfPosition {id:$spId})-[:HAS]->(s:Shelf)
                        WHERE s.deleted=false
                        RETURN s
                        """, parameters("spId", shelfPositionId));

                if (shelfCheck.hasNext()) {
                    throw new AppException("Shelf already exists for this ShelfPosition. Delete it first.", HttpStatus.BAD_REQUEST);
                }

                String shelfId = UUID.randomUUID().toString();

                tx.run("""
                        MATCH (sp:ShelfPosition {id:$spId})
                        WHERE sp.deleted=false
                        CREATE (s:Shelf {
                          id:$id,
                          shelfName:$name,
                          partNumber:$part,
                          deleted:false,
                          createdAt:$createdAt
                        })
                        CREATE (sp)-[:HAS]->(s)
                        """, parameters(
                        "spId", shelfPositionId,
                        "id", shelfId,
                        "name", shelf.getShelfName(),
                        "part", shelf.getPartNumber(),
                        "createdAt", Instant.now().toString()
                ));

                return shelfId;
            });
        } catch (AppException ex) {
            throw ex;
        } catch (Exception e) {
            throw new AppException("Failed to add shelf: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public List<Map<String, Object>> getAllShelves() {
        try (Session session = driver.session()) {
            return session.readTransaction(tx ->
                    tx.run("MATCH (s:Shelf) WHERE s.deleted=false RETURN s ORDER BY s.createdAt DESC")
                            .list(r -> r.get("s").asNode().asMap())
            );
        } catch (Exception e) {
            throw new AppException("Failed to fetch shelves: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public Map<String, Object> getShelfById(String shelfId) {
        try (Session session = driver.session()) {
            return session.readTransaction(tx -> {
                Result res = tx.run("""
                        MATCH (s:Shelf {id:$id})
                        WHERE s.deleted=false
                        RETURN s
                        """, parameters("id", shelfId));

                if (!res.hasNext()) {
                    throw new AppException("Shelf not found: " + shelfId, HttpStatus.NOT_FOUND);
                }
                return res.single().get("s").asNode().asMap();
            });
        } catch (AppException ex) {
            throw ex;
        } catch (Exception e) {
            throw new AppException("Failed to fetch shelf: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public void updateShelf(String shelfId, Shelf shelf) {
        try (Session session = driver.session()) {
            session.writeTransaction(tx -> {
                Result res = tx.run("""
                        MATCH (s:Shelf {id:$id})
                        WHERE s.deleted=false
                        SET s.shelfName=$name,
                            s.partNumber=$part
                        RETURN s
                        """, parameters(
                        "id", shelfId,
                        "name", shelf.getShelfName(),
                        "part", shelf.getPartNumber()
                ));

                if (!res.hasNext()) {
                    throw new AppException("Shelf not found: " + shelfId, HttpStatus.NOT_FOUND);
                }
                return null;
            });
        } catch (AppException ex) {
            throw ex;
        } catch (Exception e) {
            throw new AppException("Failed to update shelf: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Soft delete shelf AND free shelf position (delete relation)
    public void softDeleteShelfAndFreePosition(String shelfId) {
        try (Session session = driver.session()) {
            session.writeTransaction(tx -> {

                Result exists = tx.run("""
                        MATCH (s:Shelf {id:$id})
                        WHERE s.deleted=false
                        RETURN s
                        """, parameters("id", shelfId));

                if (!exists.hasNext()) {
                    throw new AppException("Shelf not found: " + shelfId, HttpStatus.NOT_FOUND);
                }

                // remove relation from shelfPosition and soft delete shelf
                tx.run("""
                        MATCH (sp:ShelfPosition)-[r:HAS]->(s:Shelf {id:$id})
                        WHERE sp.deleted=false AND s.deleted=false
                        SET s.deleted=true, s.deletedAt=$ts
                        DELETE r
                        """, parameters("id", shelfId, "ts", Instant.now().toString()));

                return null;
            });
        } catch (AppException ex) {
            throw ex;
        } catch (Exception e) {
            throw new AppException("Failed to delete shelf: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}