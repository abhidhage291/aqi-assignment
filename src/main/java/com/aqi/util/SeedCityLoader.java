package com.aqi.util;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Component
public class SeedCityLoader {

    @Value("${app.seed-file:/mnt/data/AQI (1).txt}")
    private String seedFile;

    private final List<String> cities = new ArrayList<>();

    @PostConstruct
    public void load() {
        try {
            if (Files.exists(Paths.get(seedFile))) {
                BufferedReader br = new BufferedReader(new FileReader(seedFile));
                String s;
                while ((s = br.readLine()) != null) {
                    s = s.trim();
                    if (!s.isEmpty()) cities.add(s);
                }
            }
        } catch (Exception e) {
        }
    }

    public List<String> getCities() {
        return List.copyOf(cities);
    }
}
