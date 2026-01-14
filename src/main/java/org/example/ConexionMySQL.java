package org.example;


import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.File;
import java.sql.*;
import java.util.TimeZone;

/**
 * Clase para la conexión con una base de datos MySQL
 *
 * @author Francisco Jesús Delgado Almirón
 */
public class ConexionMySQL {

    // Base de datos a la que nos conectamos
    private String BD;
    // Usuario de la base de datos
    private String USUARIO;
    // Contraseña del usuario de la base de datos
    private String PASS;
    // Objeto donde se almacenará nuestra conexión
    private Connection connection;
    // Indica que está en localhost
    private String HOST;
    // Zona horaria
    private TimeZone zonahoraria;

    /**
     * Constructor de la clase
     *
     * @param usuario Usuario de la base de datos
     * @param pass Contraseña del usuario
     * @param bd Base de datos a la que nos conectamos
     */
    public ConexionMySQL(String usuario, String pass, String bd) {
        HOST = "localhost:1521";
        USUARIO = usuario;
        PASS = pass;
        BD = bd;
        connection = null;
    }

    /**
     * Comprueba que el driver de MySQL esté correctamente integrado
     *
     * @throws SQLException Se lanzará cuando haya un fallo con la base de datos
     */
    private void registrarDriver() throws SQLException {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Error al conectar con MySQL: " + e.getMessage());
        }
    }

    /**
     * Conecta con la base de datos
     *
     * @throws SQLException Se lanzará cuando haya un fallo con la base de datos
     */
    public void conectar() throws SQLException {
        if (connection == null || connection.isClosed()) {
            registrarDriver();
            connection = (Connection) DriverManager.getConnection("jdbc:oracle:thin:@//" + HOST + "/" + BD, USUARIO,PASS);

        }
    }

    /**
     * Cierra la conexión con la base de datos
     *
     * @throws SQLException Se lanzará cuando haya un fallo con la base de datos
     */
    public void desconectar() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    /**
     * Ejecuta una consulta SELECT
     *
     * @param consulta Consulta SELECT a ejecutar
     * @return Resultado de la consulta
     * @throws SQLException Se lanzará cuando haya un fallo con la base de datos
     */
    public ResultSet ejecutarSelect(String consulta) throws SQLException {
        Statement stmt = connection.createStatement();
        ResultSet rset = stmt.executeQuery(consulta);

        return rset;
    }

    /**
     * Ejecuta una consulta INSERT, DELETE o UPDATE
     *
     * @param consulta Consulta INSERT, DELETE o UPDATE a ejecutar
     * @return Cantidad de filas afectadas
     * @throws SQLException Se lanzará cuando haya un fallo con la base de datos
     */
    public int ejecutarInsertDeleteUpdate(String consulta) throws SQLException {

        // Declaramos el Statement fuera del try para poder cerrarlo en el finally
        Statement stmt = null;

        try {
            // Creamos el Statement a partir de la conexión activa
            stmt = connection.createStatement();

            // Ejecutamos la consulta SQL (INSERT, UPDATE o DELETE)
            // executeUpdate devuelve el número de filas afectadas
            return stmt.executeUpdate(consulta);

        } finally {
            // Este bloque SIEMPRE se ejecuta, haya error o no

            // Comprobamos que el Statement se haya creado
            if (stmt != null) {
                // Cerramos el Statement para liberar recursos de la BD
                // Esto evita errores como ORA-01000 (demasiados cursores abiertos)
                stmt.close();
            }
        }
    }

    //Crea la tabla del equipo con el nombre proporcionado

    public void crearTablaEquipo(String nombreEquipo) throws SQLException {

        // Nombre de la tabla con prefijo EQ_
        String tabla = "EQ_" + nombreEquipo.toUpperCase();

        // Sentencia SQL de creación
        String sql = "CREATE TABLE " + tabla + " (" +
                "nombre VARCHAR2(100), " +
                "dorsal NUMBER, " +
                "demarcacion VARCHAR2(50), " +
                "nacimiento VARCHAR2(20)" +
                ")";

        ejecutarInsertDeleteUpdate(sql);
        System.out.println("Tabla creada correctamente: " + tabla);
    }

    //Crea todas las tablas de los equipos a la vez

    public void crearTodasLasTablasEquipos(String rutaEquipos) throws SQLException {

        File carpeta = new File(rutaEquipos);
        File[] archivos = carpeta.listFiles();

        if (archivos == null) return;

        // Recorremos todos los archivos
        for (File archivo : archivos) {
            if (archivo.getName().endsWith(".xml")) {

                // El nombre del equipo es el nombre del archivo
                String nombreEquipo =
                        archivo.getName().replace(".xml", "").toUpperCase();

                try {
                    crearTablaEquipo(nombreEquipo);
                } catch (SQLException e) {
                    System.out.println("Tabla ya existe: EQ_" + nombreEquipo);
                }
            }
        }
    }

    //Rellena la tabla del equipo con los datos del XML del equipo que especifiquemos

    public void rellenarTablaEquipo(String rutaEquipos, String nombreEquipo) throws SQLException {

        File archivoXML = new File(rutaEquipos + "/" + nombreEquipo.toLowerCase() + ".xml");

        // Comprobamos que el XML exista
        if (!archivoXML.exists()) {
            System.out.println("No existe el XML del equipo " + nombreEquipo);
            return;
        }

        try {
            // Leemos los jugadores del XML
            NodeList jugadores = GestorXML.leerJugadores(archivoXML);

            String tabla = "EQ_" + GestorXML.obtenerNombreEquipo(archivoXML).toUpperCase();

            // Insertamos cada jugador
            for (int i = 0; i < jugadores.getLength(); i++) {
                Element j = (Element) jugadores.item(i);

                ejecutarInsertDeleteUpdate(
                        "INSERT INTO EQ_" + nombreEquipo.toUpperCase() +
                                " (nombre, dorsal, demarcacion, nacimiento) VALUES (" +
                                "'" + j.getElementsByTagName("nombre").item(0).getTextContent().replace("'", "''") + "', " +
                                j.getElementsByTagName("dorsal").item(0).getTextContent() + ", " +
                                "'" + j.getElementsByTagName("demarcacion").item(0).getTextContent().replace("'", "''") + "', " +
                                "'" + j.getElementsByTagName("nacimiento").item(0).getTextContent().replace("'", "''") + "'" +
                                ")"
                );
            }

            System.out.println("Datos insertados en " + tabla);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Rellena todas las tablas de los equipos a la vez

    public void rellenarTodasLasTablas(String rutaEquipos) throws SQLException {

        File carpeta = new File(rutaEquipos);
        File[] archivos = carpeta.listFiles();

        if (archivos == null) return;

        for (File archivo : archivos) {
            if (archivo.getName().endsWith(".xml")) {
                String equipo = archivo.getName().replace(".xml", "");
                rellenarTablaEquipo(rutaEquipos, equipo);
            }
        }
    }

    //Muestra los jugadores de un equipo según su nombre

    public void mostrarEquipo(String nombreEquipo) throws SQLException {

        String tabla = "EQ_" + nombreEquipo.toUpperCase();

        ResultSet rs = ejecutarSelect(
                "SELECT nombre, dorsal, demarcacion, nacimiento FROM " + tabla
        );

        while (rs.next()) {
            System.out.println("Nombre: " + rs.getString("nombre"));
            System.out.println("Dorsal: " + rs.getInt("dorsal"));
            System.out.println("Demarcación: " + rs.getString("demarcacion"));
            System.out.println("Nacimiento: " + rs.getString("nacimiento"));
            System.out.println("---------------------------");
        }
    }

    //Elimina todas las tablas de la base de datos

    public void eliminarTablasEquipos() throws SQLException {

        ResultSet rs = ejecutarSelect(
                "SELECT table_name FROM user_tables WHERE table_name LIKE 'EQ_%'"
        );

        while (rs.next()) {
            ejecutarInsertDeleteUpdate(
                    "DROP TABLE " + rs.getString(1)
            );
        }

        System.out.println("Tablas de equipos eliminadas.");
    }
}
