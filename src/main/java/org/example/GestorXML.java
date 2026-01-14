package org.example;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.File;

public class GestorXML {

    public static NodeList leerJugadores(File archivoXML) throws Exception {

        // Creamos una fábrica de parseadores XML
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        // Creamos un parseador concreto a partir de la fábrica
        DocumentBuilder builder = factory.newDocumentBuilder();

        // Parseamos el archivo XML y obtenemos un Document (representación en memoria del XML)
        Document doc = builder.parse(archivoXML);

        // Normalizamos el documento (combina nodos de texto adyacentes, elimina nodos vacíos)
        doc.getDocumentElement().normalize();

        // Devolvemos todos los elementos <jugador> del XML
        return doc.getElementsByTagName("jugador");
    }

    public static String obtenerNombreEquipo(File archivoXML) throws Exception {

        // Creamos la fábrica y el builder (igual que antes)
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        // Parseamos el archivo XML para obtener el Document
        Document doc = builder.parse(archivoXML);

        // Obtenemos el nodo raíz (<equipo>) y su atributo "nombre"
        // Lo convertimos a mayúsculas para mantener consistencia en los nombres de las tablas
        return doc.getDocumentElement()
                .getAttribute("nombre")
                .toUpperCase();
    }
}