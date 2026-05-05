package com.example.mongo;

import com.example.model.dao.UserDAO;
import com.example.model.dao.UserDAOImpl;
import com.example.model.User;
import com.example.util.ConnectionManager;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;

import java.util.List;
import java.util.Scanner;

public class MainMongo {
    public static void main(String[] args) {
        UserDAO dao = new UserDAOImpl();
       MongoClient client = ConnectionManager.getMongoClient();
        MongoDatabase database = client.getDatabase(ConnectionManager.getDataSource().getDatabase());
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Menú MongoDB ===");
            System.out.println("1. Crear un usuario");
            System.out.println("2. Eliminar un usuario");
            System.out.println("3. Listar todos los usuarios");
            System.out.println("4. Obtener un usuario por ID");
            System.out.println("5. Actualizar un usuario");
            System.out.println("6. Crear una colección nueva");
            System.out.println("7. Eliminar una colección por nombre");
            System.out.println("8. Mostrar todas las colecciones");
            System.out.println("9. Encontrar usuario por nombre");
            System.out.println("10. Listar usuarios ordenados");
            System.out.println("11. Obtener número de usuarios");
            System.out.println("12. Activar todos los usuarios");
            System.out.println("13. Salir");
            System.out.print("Selecciona una opción: ");

            int opcion;
            try {
                opcion = scanner.nextInt();
                scanner.nextLine(); // Consumir newline
            } catch (Exception e) {
                System.out.println("Error: Solo se permiten números enteros correspondientes a las opciones listadas.");
                scanner.nextLine(); // Limpiar buffer
                continue;
            }

            switch (opcion) {
                case 1:
                    crearUsuario(dao, scanner);
                    break;
                case 2:
                    eliminarUsuario(dao, scanner);
                    break;
                case 3:
                    listarUsuarios(dao);
                    break;
                case 4:
                    obtenerUsuarioPorId(dao, scanner);
                    break;
                case 5:
                    actualizarUsuario(dao, scanner);
                    break;
                case 6:
                    crearColeccion(database, scanner);
                    break;
                case 7:
                    eliminarColeccion(database, scanner);
                    break;
                case 8:
                    mostrarColecciones(database);
                    break;
                case 9:
                    obtenerUsuarioPorNombre(dao, scanner);
                    break;
                case 10:
                    listarUsuariosOrdenados(dao, scanner);
                    break;
                case 11:
                    obtenerNumeroUsuarios(dao);
                    break;
                case 12:
                    activarTodosUsuarios(dao);
                    break;
                case 13:
                    System.out.println("Saliendo...");
                    scanner.close();
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    private static void crearUsuario(UserDAO dao, Scanner scanner) {
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Edad: ");
        int edad = scanner.nextInt();
        scanner.nextLine();
        User user = new User(null, nombre, edad);
        dao.insert(user);
        System.out.println("Usuario creado con ID: " + user.getId());
    }

    private static void eliminarUsuario(UserDAO dao, Scanner scanner) {
        System.out.print("ID del usuario a eliminar: ");
        String idEliminar = scanner.nextLine();
        boolean eliminado = dao.delete(idEliminar);
        System.out.println(eliminado ? "Usuario eliminado." : "Usuario no encontrado.");
    }

    private static void listarUsuarios(UserDAO dao) {
        System.out.println("Usuarios:");
        for (User u : dao.findAll()) {
            System.out.println(u.getId() + " - " + u.getName() + " - " + u.getAge());
        }
    }

    private static void obtenerUsuarioPorId(UserDAO dao, Scanner scanner) {
        System.out.print("ID del usuario: ");
        String idBuscar = scanner.nextLine();
        User encontrado = dao.findById(idBuscar);
        if (encontrado != null) {
            System.out.println("Usuario: " + encontrado.getId() + " - " + encontrado.getName() + " - " + encontrado.getAge());
        } else {
            System.out.println("Usuario no encontrado.");
        }
    }

    private static void obtenerUsuarioPorNombre(UserDAO dao, Scanner scanner) {
        System.out.print("Nombre del usuario: ");
        String nombreBuscar = scanner.nextLine();
        User encontrado = dao.findByName(nombreBuscar);
        if (encontrado != null) {
            System.out.println("Usuario: " + encontrado.getId() + " - " + encontrado.getName() + " - " + encontrado.getAge());
        } else {
            System.out.println("Usuario no encontrado.");
        }
    }

    private static void listarUsuariosOrdenados(UserDAO dao, Scanner scanner) {
        System.out.println("\nOrdenar por:");
        System.out.println("1. Nombre");
        System.out.println("2. Edad");
        System.out.print("Selecciona una opción: ");
        
        int opcionOrden;
        try {
            opcionOrden = scanner.nextInt();
            scanner.nextLine();
        } catch (Exception e) {
            System.out.println("Error: Solo se permiten números enteros.");
            scanner.nextLine();
            return;
        }
        
        System.out.println("\nOrden:");
        System.out.println("1. Ascendente");
        System.out.println("2. Descendente");
        System.out.print("Selecciona una opción: ");
        
        int opcionAscDesc;
        try {
            opcionAscDesc = scanner.nextInt();
            scanner.nextLine();
        } catch (Exception e) {
            System.out.println("Error: Solo se permiten números enteros.");
            scanner.nextLine();
            return;
        }
        
        String sortBy = (opcionOrden == 1) ? "name" : "age";
        boolean ascending = (opcionAscDesc == 1);
        
        List<User> usuarios = dao.findAllSorted(sortBy, ascending);
        
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios en la base de datos.");
        } else {
            System.out.println("\nUsuarios:");
            for (User u : usuarios) {
                System.out.println(u.getId() + " - " + u.getName() + " - " + u.getAge());
            }
        }
    }

    private static void actualizarUsuario(UserDAO dao, Scanner scanner) {
        System.out.print("ID del usuario a actualizar: ");
        String idActualizar = scanner.nextLine();
        User userActualizar = dao.findById(idActualizar);
        if (userActualizar != null) {
            System.out.print("Nuevo nombre: ");
            String nuevoNombre = scanner.nextLine();
            System.out.print("Nueva edad: ");
            int nuevaEdad = scanner.nextInt();
            scanner.nextLine();
            userActualizar.setName(nuevoNombre);
            userActualizar.setAge(nuevaEdad);
            boolean actualizado = dao.update(userActualizar);
            System.out.println(actualizado ? "Usuario actualizado." : "Error al actualizar.");
        } else {
            System.out.println("Usuario no encontrado.");
        }
    }

    private static void obtenerNumeroUsuarios(UserDAO dao) {
        long cantidad = dao.count();
        System.out.println("Número de usuarios en la colección: " + cantidad);
    }

    private static void activarTodosUsuarios(UserDAO dao) {
        long actualizados = dao.updateActiveAll(true);
        System.out.println("Se activaron " + actualizados + " usuarios.");
    }

    private static void crearColeccion(MongoDatabase database, Scanner scanner) {
        System.out.print("Nombre de la colección a crear: ");
        String colCrear = scanner.nextLine();
        
        // Comprobar si la colección ya existe
        boolean existe = false;
        for (String col : database.listCollectionNames()) {
            if (col.equals(colCrear)) {
                existe = true;
                break;
            }
        }
        
        if (existe) {
            System.out.println("Error: La colección '" + colCrear + "' ya existe.");
        } else {
            try {
                database.createCollection(colCrear);
                System.out.println("Colección '" + colCrear + "' creada.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void eliminarColeccion(MongoDatabase database, Scanner scanner) {
        System.out.print("Nombre de la colección a eliminar: ");
        String colEliminar = scanner.nextLine();
        try {
            database.getCollection(colEliminar).drop();
            System.out.println("Colección '" + colEliminar + "' eliminada.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void mostrarColecciones(MongoDatabase database) {
        System.out.println("Colecciones en la base de datos:");
        for (String col : database.listCollectionNames()) {
            System.out.println("- " + col);
        }
    }
}