package com.example.util;



import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConnectionManager {

    private static final String HOST_KEY = "mongodb.host";
    private static final String PORT_KEY = "mongodb.port";
    private static final String DB_KEY   = "mongodb.database";

    private static MongoDataSource dataSource = null;
    private static MongoClient mongoClient = null;

    private ConnectionManager() {
    }

    public static MongoDataSource getDataSource() {
        if (dataSource == null) {
            // Leemos del classpath, no de una ruta física del disco
            try (InputStream is = ConnectionManager.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (is == null) throw new IOException("Archivo db.properties no encontrado");
          
                Properties props = new Properties();
                props.load(is);

                String host = props.getProperty(HOST_KEY, "localhost");
                int port = Integer.parseInt(props.getProperty(PORT_KEY, "27017"));
                String db = props.getProperty(DB_KEY, "test");

                dataSource = new MongoDataSource(host, port, db);

             } catch (Exception e) {
                // Aquí podrías usar tu nuevo logger de SLF4J
                System.err.println("Error crítico configurando DataSource: " + e.getMessage());
            }
        }
        return dataSource;
    }

  

    public static MongoClient getMongoClient() {
        if (mongoClient == null) {
            MongoDataSource ds = getDataSource();
            if (ds != null) {
                mongoClient = MongoClients.create(ds.getConnectionString());

                // Registramos el shutdown hook SOLO la primera vez
                Runtime.getRuntime().addShutdownHook(
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            if (mongoClient != null) {
                                System.out.println("Cerrando MongoClient...");
                                mongoClient.close();
                            }
                        }
                    })
                );
            }
        }
        return mongoClient;
    }
}

