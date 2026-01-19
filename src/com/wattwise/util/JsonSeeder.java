package com.wattwise.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.wattwise.dao.ApplianceDAO;
import com.wattwise.dao.CategoryDAO;
import com.wattwise.models.*;

import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Utility class for seeding initial data from JSON file using GSON.
 * Demonstrates third-party library integration.
 */
public class JsonSeeder {
    private Gson gson;
    private ApplianceDAO applianceDAO;
    private CategoryDAO categoryDAO;

    public JsonSeeder() {
        this.gson = new Gson();
        this.applianceDAO = new ApplianceDAO();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Seed appliances from JSON file.
     */
    public void seedFromFile(String filePath) {
        try (FileReader reader = new FileReader(filePath)) {
            seedFromReader(reader);
        } catch (Exception e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Seed appliances from classpath resource.
     */
    public void seedFromResource(String resourcePath) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                System.err.println("Resource not found: " + resourcePath);
                return;
            }
            seedFromReader(new InputStreamReader(is));
        } catch (Exception e) {
            System.err.println("Error reading resource: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void seedFromReader(Reader reader) {
        Type listType = new TypeToken<List<ApplianceSeedData>>(){}.getType();
        List<ApplianceSeedData> seedData = gson.fromJson(reader, listType);

        if (seedData == null || seedData.isEmpty()) {
            System.out.println("No seed data found.");
            return;
        }

        int added = 0;
        int skipped = 0;

        for (ApplianceSeedData data : seedData) {
            // Check if code already exists
            if (applianceDAO.codeExists(data.code)) {
                skipped++;
                continue;
            }

            // Find category
            Category category = categoryDAO.findByName(data.category);
            if (category == null) {
                System.err.println("Category not found: " + data.category + " for " + data.name);
                skipped++;
                continue;
            }

            // Create appliance
            Appliance appliance;
            if ("VARIABLE".equals(data.type)) {
                appliance = new VariableLoadAppliance(data.code, data.name, data.watts, category);
            } else {
                appliance = new ConstantLoadAppliance(data.code, data.name, data.watts, category);
            }

            if (applianceDAO.insert(appliance)) {
                added++;
            } else {
                skipped++;
            }
        }

        System.out.println("Seeding complete: " + added + " added, " + skipped + " skipped.");
    }

    /**
     * Internal class for JSON deserialization.
     */
    private static class ApplianceSeedData {
        String code;
        String name;
        int watts;
        String category;
        String type;
    }
}
