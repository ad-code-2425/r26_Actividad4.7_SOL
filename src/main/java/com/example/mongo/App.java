package com.example.mongo;



import com.example.model.dao.UserDAO;
import com.example.model.dao.UserDAOImpl;
import com.example.model.User;
import com.example.util.ConnectionManager;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;

public class App {
    public static void main(String[] args) {

        UserDAO dao = new UserDAOImpl();

        // Insertar usuario
        User u = new User("u1", "Carlos", 30);
        dao.insert(u);
        System.out.println("Usuario insertado");

        // Buscar por ID
        User found = dao.findById("u1");
        System.out.println("Encontrado: " + found.getName());

        // Listar todos
        System.out.println("Todos los usuarios:");
        dao.findAll().forEach(x -> System.out.println(x.getName()));

        // Borrar
        dao.delete("u1");
        System.out.println("Usuario eliminado");

        // Demo de crear y eliminar colecciones
        demoCollectionManagement();
    }

    private static void demoCollectionManagement() {
        MongoClient client = ConnectionManager.getMongoClient();
        MongoDatabase database = client.getDatabase(ConnectionManager.getDataSource().getDatabase());

        String collectionName = "demo_collection";

        // Crear colección
        try {
            database.createCollection(collectionName);
            System.out.println("Colección '" + collectionName + "' creada exitosamente.");
        } catch (Exception e) {
            System.out.println("Error al crear colección: " + e.getMessage());
        }

        // Verificar si existe
        boolean exists = database.listCollectionNames().into(new java.util.ArrayList<>()).contains(collectionName);
        System.out.println("¿Colección '" + collectionName + "' existe? " + exists);

        // Eliminar colección
        try {
            database.getCollection(collectionName).drop();
            System.out.println("Colección '" + collectionName + "' eliminada exitosamente.");
        } catch (Exception e) {
            System.out.println("Error al eliminar colección: " + e.getMessage());
        }

        // Verificar que ya no existe
        exists = database.listCollectionNames().into(new java.util.ArrayList<>()).contains(collectionName);
        System.out.println("¿Colección '" + collectionName + "' existe después de eliminar? " + exists);
    }
}

