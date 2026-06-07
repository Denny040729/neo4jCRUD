package com.mycompany.neo4jcrud.bean;


import org.neo4j.driver.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.InputStream;
import java.util.Properties;

public class neo4jBean {
    
    private static final Logger logger = LoggerFactory.getLogger(neo4jBean.class);
    private Driver driver;
    private String uri;
    private String username;
    private String password;
    
    // Constructor que lee un archivo de propiedades (ej: neo4j.properties)
    public neo4jBean() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("neo4j.properties")) {
            if (input == null) {
                logger.error("No se encontró el archivo neo4j.properties en el classpath");
                return;
            }
            Properties props = new Properties();
            props.load(input);
            this.uri = props.getProperty("uri", "bolt://localhost:7687");
            this.username = props.getProperty("username", "neo4j");
            this.password = props.getProperty("password", "password");
            
            this.driver = GraphDatabase.driver(uri, AuthTokens.basic(username, password));
            logger.info("Driver Neo4j inicializado para URI: {}", uri);
        } catch (Exception e) {
            logger.error("Error al cargar la configuración de Neo4j", e);
            throw new RuntimeException(e);
        }
    }
    
    // Obtener una sesión (se debe cerrar al finalizar cada operación)
    public Session getSession() {
        if (driver == null) {
            throw new IllegalStateException("Driver Neo4j no inicializado");
        }
        return driver.session();
    }
    
    // Obtener el driver directamente (opcional)
    public Driver getDriver() {
        return driver;
    }
    
    // Verificar la conexión con un ping simple
    public boolean checkConnection() {
        try (Session session = getSession()) {
            Result result = session.run("RETURN 1");
        logger.error("La conexión a Neo4j fue un exito");

            return result.hasNext();
        } catch (Exception e) {
            logger.error("Fallo la verificación de conexión a Neo4j", e);
            return false;
        }
    }
    
    // Cerrar el driver al finalizar la aplicación
    public void close() {
        if (driver != null) {
            driver.close();
            logger.info("Driver Neo4j cerrado correctamente");
        }
    }
}