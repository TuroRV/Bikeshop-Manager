package com.jarv.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ClientConfig {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ClientConfig.class.getClassLoader().getResourceAsStream("client.properties")) {
        properties.load(input);
        } catch (IOException e) {
            System.out.println("Error cargando client.properties");
            e.printStackTrace();
        }
    }

    public static String get(String key){
        return properties.getProperty(key);
    }

}
