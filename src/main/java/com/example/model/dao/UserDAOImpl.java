package com.example.model.dao;



import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Sorts.ascending;
import static com.mongodb.client.model.Sorts.descending;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import com.example.model.User;
import com.example.util.ConnectionManager;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.UpdateResult;

public class UserDAOImpl implements UserDAO {

    private final MongoCollection<Document> collection;

    public UserDAOImpl() {
        MongoClient client = ConnectionManager.getMongoClient();
        String dbName = ConnectionManager.getDataSource().getDatabase();
        MongoDatabase db = client.getDatabase(dbName);
        this.collection = db.getCollection("users");
    }

    @Override
    public User insert(User user) {
        if (user.getId() == null || user.getId().isBlank()) {
            user.setId(new ObjectId().toHexString());
        }

        Document doc = new Document("_id", user.getId())
                .append("name", user.getName())
                .append("age", user.getAge());

        collection.insertOne(doc);
        return user;
    }

    @Override
    public User findById(String id) {
        Document doc = collection.find(eq("_id", id)).first();
        if (doc == null) {
            return null;
        }
        return mapDocumentToUser(doc);
    }

    @Override
    public User findByName(String name) {
        Document doc = collection.find(eq("name", name)).first();
        if (doc == null) {
            return null;
        }
        return mapDocumentToUser(doc);
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        for (Document doc : collection.find()) {
            users.add(mapDocumentToUser(doc));
        }
        return users;
    }

    @Override
    public List<User> findAllSorted(String sortBy, boolean ascending) {
        List<User> users = new ArrayList<>();
       Bson sortOrder = ascending ? ascending(sortBy) : descending(sortBy);
        for (Document doc : collection.find().sort(sortOrder)) {
            users.add(mapDocumentToUser(doc));
        }
        return users;
    }
    @Override
    public long count() {
        return collection.countDocuments();
    }

    @Override
    public long updateActiveAll(boolean active) {
        return collection.updateMany(new Document(), new Document("$set", new Document("active", active))).getModifiedCount();
    }
    @Override
    public boolean delete(String id) {
        return collection.deleteOne(eq("_id", id)).getDeletedCount() > 0;
    }

    @Override
    public boolean update(User user) {
        Document doc = new Document("_id", user.getId())
                .append("name", user.getName())
                .append("age", user.getAge());

        UpdateResult result = collection.replaceOne(eq("_id", user.getId()), doc);
        return result.getMatchedCount() > 0;
    }

    private User mapDocumentToUser(Document doc) {
        return new User(
                doc.getString("_id"),
                doc.getString("name"),
                doc.getInteger("age")
        );
    }
}

