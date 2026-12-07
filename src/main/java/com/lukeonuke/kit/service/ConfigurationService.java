package com.lukeonuke.kit.service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HexFormat;
import java.util.Properties;

public class ConfigurationService {
    private static ConfigurationService instance = null;
    private static Properties props;

    public ConfigurationService() {
        props = new Properties();
        File file = new File("config.properties");
        if(!file.exists()) {
            // Copy file from classpath
            try (FileWriter fw = new FileWriter(file)) {
                props.put("kkdc-password", "");
                props.store(fw, "Unified KIT config, if on server disregard client settings. If you are on the client, disregard settings related to server.");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }
        try (FileReader fr = new FileReader(file)) {
            props.load(fr);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static ConfigurationService getInstance() {
        if (instance == null) instance = new ConfigurationService();
        return instance;
    }

    public byte[] getKKDCPassword(){
        return HexFormat.of().parseHex(props.getProperty("kkdc-password").replace(" ", ""));
    }
}
