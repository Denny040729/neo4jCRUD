package com.mycompany.neo4jcrud.utiles;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigFile {
    private final String fileName;

    public ConfigFile(String fileName) {
        this.fileName = fileName;
    }

    public Properties readPropertiesFile() throws IOException {
        Properties properties = new Properties();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        try (InputStream input = classLoader.getResourceAsStream(fileName)) {
            if (input == null) {
                throw new IOException("No se encontro el archivo " + fileName);
            }
            properties.load(input);
        }

        return properties;
    }
}
