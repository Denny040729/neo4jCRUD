package com.mycompany.neo4jcrud.utiles;

import java.util.Properties;
import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConexionNeo4j {
    private static final Logger logger = LoggerFactory.getLogger(ConexionNeo4j.class);

    private String uri;
    private String username;
    private String password;
    private Driver driver;

    public ConexionNeo4j() {
        try {
            ConfigFile configFile = new ConfigFile("neo4j.properties");
            Properties properties = configFile.readPropertiesFile();
            this.uri = properties.getProperty("uri");
            this.username = properties.getProperty("username");
            this.password = properties.getProperty("password");
        } catch (Exception e) {
            logger.error("Error recuperando configuracion de Neo4j: {}", e.getMessage());
        }
    }

    public boolean crearConexion() {
        try {
            if (driver == null) {
                driver = GraphDatabase.driver(uri, AuthTokens.basic(username, password));
            }
            return ping();
        } catch (Exception e) {
            logger.error("No se pudo crear la conexion con Neo4j: {}", e.getMessage());
            cerrarConexion();
            return false;
        }
    }

    public Session getSession() throws Exception {
        if (driver == null && !crearConexion()) {
            throw new Exception("No se ha podido crear la conexion con Neo4j");
        }
        return driver.session();
    }

    private boolean ping() {
        try (Session session = driver.session()) {
            Result result = session.run("RETURN 1 AS ok");
            return result.single().get("ok").asInt() == 1;
        } catch (Exception e) {
            logger.error("Error Ping Neo4j: {}", e.getMessage());
            return false;
        }
    }

    public void cerrarConexion() {
        if (driver != null) {
            driver.close();
            driver = null;
            logger.info("Se ha cerrado la conexion con Neo4j");
        }
    }
}
