package com.aqi.service;

import com.aqi.util.SeedCityLoader;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

@Service
public class AqiService {

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String token;
    private final SeedCityLoader seedCityLoader;
    private Cache<String, JsonNode> cache;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${cache.maximum-size:500}")
    private int max;

    @Value("${cache.expire-seconds:600}")
    private int ttl;

    public AqiService(RestTemplate restTemplate,
                      @Value("${app.aqicn.base-url}") String baseUrl,
                      @Value("${app.aqicn.token}") String token,
                      SeedCityLoader seedCityLoader) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.token = token;
        this.seedCityLoader = seedCityLoader;
    }

    @PostConstruct
    public void init() {
        cache = Caffeine.newBuilder().maximumSize(max).expireAfterWrite(Duration.ofSeconds(ttl)).build();
    }

    public JsonNode search(String q) throws Exception {
        String key = "s:" + q.toLowerCase();
        JsonNode c = cache.getIfPresent(key);
        if (c != null) return c;
        String url = baseUrl + "/search/?keyword=" + URLEncoder.encode(q, StandardCharsets.UTF_8) + "&token=" + token;
        String r = restTemplate.getForObject(url, String.class);
        JsonNode n = mapper.readTree(r);
        cache.put(key, n);
        return n;
    }

    public JsonNode city(String cty) throws Exception {
        String key = "c:" + cty.toLowerCase();
        JsonNode c = cache.getIfPresent(key);
        if (c != null) return c;
        String url = baseUrl + "/feed/" + URLEncoder.encode(cty, StandardCharsets.UTF_8) + "/?token=" + token;
        String r = restTemplate.getForObject(url, String.class);
        JsonNode n = mapper.readTree(r);
        cache.put(key, n);
        return n;
    }

    public List<String> seeds() {
        return seedCityLoader.getCities();
    }
}
