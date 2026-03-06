package com.example.Assignment.Repository;

import com.example.Assignment.ExceptionLayer.AppException;
import com.example.Assignment.models.ShelfPosition;
import org.neo4j.driver.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Map;

import static org.neo4j.driver.Values.parameters;

@Repository
public class ShelfPositionRepository {

    private final Driver driver;

    public ShelfPositionRepository(Driver driver) {
        this.driver = driver;
    }

    public Map<String, Object> getShelfPositionById(String id) {
        try (Session session = driver.session()) {
            return session.readTransaction(tx -> {
                Result res = tx.run("""
                        MATCH (sp:ShelfPosition {id:$id})
                        WHERE sp.deleted=false
                        RETURN sp
                        """, parameters("id", id));

                if (!res.hasNext()) {
                    throw new AppException("ShelfPosition not found: " + id, HttpStatus.NOT_FOUND);
                }
                return res.single().get("sp").asNode().asMap();
            });
        } catch (AppException ex) {
            throw ex;
        } catch (Exception e) {
            throw new AppException("Failed to fetch shelf position: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public void updateShelfPosition(String id, ShelfPosition sp) {
        try (Session session = driver.session()) {
            session.writeTransaction(tx -> {
                Result res = tx.run("""
                        MATCH (sp:ShelfPosition {id:$id})
                        WHERE sp.deleted=false
                        SET sp.positionNumber=$pos
                        RETURN sp
                        """, parameters("id", id, "pos", sp.getPositionNumber()));

                if (!res.hasNext()) {
                    throw new AppException("ShelfPosition not found: " + id, HttpStatus.NOT_FOUND);
                }
                return null;
            });
        } catch (AppException ex) {
            throw ex;
        } catch (Exception e) {
            throw new AppException("Failed to update shelf position: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public void softDeleteShelfPosition(String id) {
        try (Session session = driver.session()) {
            session.writeTransaction(tx -> {
                Result res = tx.run("""
                        MATCH (sp:ShelfPosition {id:$id})
                        WHERE sp.deleted=false
                        SET sp.deleted=true, sp.deletedAt=$ts
                        RETURN sp
                        """, parameters("id", id, "ts", Instant.now().toString()));

                if (!res.hasNext()) {
                    throw new AppException("ShelfPosition not found: " + id, HttpStatus.NOT_FOUND);
                }

                // If shelf exists, soft delete shelf + remove relation (free up)
                tx.run("""
                        MATCH (sp:ShelfPosition {id:$id})
                        OPTIONAL MATCH (sp)-[r:HAS]->(s:Shelf)
                        WHERE s.deleted=false
                        SET s.deleted=true, s.deletedAt=$ts
                        DELETE r
                        """, parameters("id", id, "ts", Instant.now().toString()));

                return null;
            });
        } catch (AppException ex) {
            throw ex;
        } catch (Exception e) {
            throw new AppException("Failed to delete shelf position: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}