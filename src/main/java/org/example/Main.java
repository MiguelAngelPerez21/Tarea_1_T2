package org.example;

import java.sql.SQLException;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    // Creamos un objeto estático de conexión a la base de datos Oracle
    // Usamos el usuario system, contraseña Medac y el servicio xe
    public static ConexionMySQL conexion = new ConexionMySQL("system", "Medac", "xe");

    // Método principal del programa
    static void main() {

        // Scanner para leer opciones y datos introducidos por el usuario
        Scanner teclado = new Scanner(System.in);

        // Variable de control para mantener el menú activo
        boolean dentro = true;

        // Variable donde se almacenará la opción elegida
        int opcion;

        // Bucle principal del menú
        while (dentro == true) {

            // Mostramos el menú principal por pantalla
            System.out.println("-- MAIN MENU --");
            System.out.println("1. Crear tabla por nombre de equipo");
            System.out.println("2. Rellenar tabla por nombre de equipo");
            System.out.println("3. Crear todas las tablas");
            System.out.println("4. Rellenar todas las tablas");
            System.out.println("5. Mostrar equipo");
            System.out.println("6. Eliminar tablas");
            System.out.println("7. Salir");
            System.out.println("Selecciona una opcion: ");

            // Leemos la opción seleccionada por el usuario
            opcion = teclado.nextInt();

            // Evaluamos la opción elegida
            switch (opcion) {

                // Opción 1: Crear una tabla para un equipo concreto
                case 1:
                    try {
                        // Abrimos la conexión con la base de datos
                        conexion.conectar();

                        // Pedimos el nombre del equipo
                        System.out.println("Introduce el nombre del equipo a crear:");
                        String nombreEquipo = teclado.next();

                        // Creamos la tabla del equipo
                        conexion.crearTablaEquipo(nombreEquipo);

                        // Cerramos la conexión
                        conexion.desconectar();

                    } catch (SQLException e) {
                        // En caso de error SQL lanzamos una excepción
                        throw new RuntimeException(e);
                    }
                    break;

                // Opción 2: Rellenar la tabla de un equipo concreto
                case 2:
                    try {
                        // Abrimos la conexión
                        conexion.conectar();

                        // Pedimos el nombre del equipo a rellenar
                        System.out.println("Introduce el nombre del equipo a rellenar:");
                        String nombreEquipo = teclado.next();

                        // Leemos el XML del equipo y rellenamos su tabla
                        conexion.rellenarTablaEquipo(
                                "src/main/resources/Equipos",
                                nombreEquipo
                        );

                        // Cerramos la conexión
                        conexion.desconectar();

                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    break;

                // Opción 3: Crear todas las tablas de equipos automáticamente
                case 3:
                    try {
                        // Abrimos la conexión
                        conexion.conectar();

                        // Creamos todas las tablas leyendo los XML
                        conexion.crearTodasLasTablasEquipos(
                                "src/main/resources/Equipos"
                        );

                        System.out.println("Todas las tablas han sido creadas.");

                        // Cerramos la conexión
                        conexion.desconectar();

                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    break;

                // Opción 4: Rellenar todas las tablas de equipos
                case 4:
                    try {
                        // Abrimos la conexión
                        conexion.conectar();

                        // Rellenamos todas las tablas con los datos de los XML
                        conexion.rellenarTodasLasTablas(
                                "src/main/resources/Equipos"
                        );

                        System.out.println("Todas las tablas han sido rellenadas.");

                        // Cerramos la conexión
                        conexion.desconectar();

                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    break;

                // Opción 5: Mostrar los jugadores de un equipo
                case 5:
                    try {
                        // Abrimos la conexión
                        conexion.conectar();

                        // Pedimos el nombre del equipo a mostrar
                        System.out.println("Introduce el nombre del equipo a mostrar:");
                        String nombreEquipo = teclado.next();

                        // Mostramos los jugadores del equipo
                        conexion.mostrarEquipo(nombreEquipo.toUpperCase());

                        // Cerramos la conexión
                        conexion.desconectar();

                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    break;

                // Opción 6: Eliminar todas las tablas de equipos
                case 6:
                    try {
                        // Abrimos la conexión
                        conexion.conectar();

                        // Eliminamos todas las tablas cuyo nombre empieza por EQ_
                        conexion.eliminarTablasEquipos();

                        System.out.println("Todas las tablas han sido eliminadas.");

                        // Cerramos la conexión
                        conexion.desconectar();

                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    break;

                // Opción 7: Salir del programa
                case 7:
                    // Cambiamos la variable de control para salir del bucle
                    dentro = false;
                    break;

                // Opción por defecto si el número no es válido
                default:
                    System.out.println(
                            "Opción no válida. Por favor, selecciona un número entre 1 - 7"
                    );
                    break;
            }
        }
    }
}