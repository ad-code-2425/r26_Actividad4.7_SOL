package com.example.model.dao;

import com.example.model.User;
import com.example.util.ConnectionManager;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserDAOImplTest {

    private static MongoDatabase database;
    private UserDAOImpl dao;

    @BeforeAll
    static void initDatabase() {
        MongoClient client = ConnectionManager.getMongoClient();
        assertNotNull(client, "MongoClient should not be null");
        database = client.getDatabase(ConnectionManager.getDataSource().getDatabase());
        assertNotNull(database, "MongoDatabase should not be null");
    }

    @BeforeEach
    void setUp() {
        dao = new UserDAOImpl();
        database.getCollection("users").drop();
    }

    @AfterEach
    void tearDown() {
        database.getCollection("users").drop();
    }

    @Test
    void insertShouldReturnUserWithIdAndFindById() {
        User user = new User(null, "Alice", 30);
        User inserted = dao.insert(user);

        assertNotNull(inserted.getId());
        assertEquals("Alice", inserted.getName());
        assertEquals(30, inserted.getAge());

        User found = dao.findById(inserted.getId());
        assertNotNull(found);
        assertEquals(inserted.getId(), found.getId());
        assertEquals("Alice", found.getName());
        assertEquals(30, found.getAge());
    }

    @Test
    void updateShouldReturnTrueWhenDocumentExists() {
        User user = dao.insert(new User(null, "Bob", 25));
        user.setAge(26);

        assertTrue(dao.update(user));

        User found = dao.findById(user.getId());
        assertNotNull(found);
        assertEquals(26, found.getAge());
    }

    @Test
    void updateShouldReturnFalseWhenDocumentDoesNotExist() {
        assertFalse(dao.update(new User("missing-id", "Ghost", 99)));
    }

    @Test
    void deleteShouldReturnTrueWhenDocumentExists() {
        User user = dao.insert(new User(null, "Carl", 45));

        assertTrue(dao.delete(user.getId()));
        assertNull(dao.findById(user.getId()));
    }

    @Test
    void deleteShouldReturnFalseWhenDocumentDoesNotExist() {
        assertFalse(dao.delete("missing-id"));
    }

    @Test
    void findAllShouldReturnInsertedUsers() {
        dao.insert(new User(null, "A", 1));
        dao.insert(new User(null, "B", 2));

        List<User> all = dao.findAll();
        assertEquals(2, all.size());
    }
}
