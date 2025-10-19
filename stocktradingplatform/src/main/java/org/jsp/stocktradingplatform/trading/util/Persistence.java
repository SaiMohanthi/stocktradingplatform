package org.jsp.stocktradingplatform.trading.util;

import org.jsp.stocktradingplatform.trading.model.User;
import org.jsp.stocktradingplatform.trading.model.Stock;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.*;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple JSON persistence helper for users/portfolios and reading initial stocks.
 */
public class Persistence {
    private final File userFile;
    private final ObjectMapper mapper;

    public Persistence(String userFilePath) {
        this.userFile = new File(userFilePath);
        this.mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public List<User> loadUsers() {
        try {
            if (!userFile.exists()) {
                return new ArrayList<>();
            }
            return mapper.readValue(userFile, new TypeReference<List<User>>() {});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public void saveUsers(List<User> users) {
        try {
            if (!userFile.getParentFile().exists()) {
                userFile.getParentFile().mkdirs();
            }
            mapper.writerWithDefaultPrettyPrinter().writeValue(userFile, users);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads initial stocks from a resource JSON file on the classpath.
     */
    public static List<Stock> loadStocksFromResource(String resourcePath) {
        ObjectMapper m = new ObjectMapper();
        m.registerModule(new JavaTimeModule());
        try (InputStream is = Persistence.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                System.err.println("Resource not found: " + resourcePath);
                return new ArrayList<>();
            }
            return m.readValue(is, new TypeReference<List<Stock>>() {});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
