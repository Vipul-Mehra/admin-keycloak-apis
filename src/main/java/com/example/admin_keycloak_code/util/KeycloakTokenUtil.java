package com.example.admin_keycloak_code.util;

import com.example.admin_keycloak_code.model.KeycloakConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class KeycloakTokenUtil {

    private final KeycloakConfig config;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Admin client credentials here, replace with your real admin client
    private final String adminClientId = "admin-cli";
    private final String adminClientSecret = ""; // usually empty for admin-cli
    private final String adminUsername = "admin"; // your keycloak admin username
    private final String adminPassword = "admin_password"; // your keycloak admin password
    private final String realm = "master"; // default admin realm

    private String cachedToken;
    private long expiryTimeMillis;

    public String getAdminToken() {
        if (cachedToken != null && System.currentTimeMillis() < expiryTimeMillis) {
            return cachedToken;
        }

        String tokenUrl = config.getBaseUrl() + "/realms/" + realm + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "password");
        formData.add("client_id", adminClientId);
        formData.add("username", adminUsername);
        formData.add("password", adminPassword);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(formData, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(tokenUrl, HttpMethod.POST, request, String.class);
            JsonNode jsonNode = objectMapper.readTree(response.getBody());

            cachedToken = jsonNode.get("access_token").asText();
            int expiresIn = jsonNode.get("expires_in").asInt();
            expiryTimeMillis = System.currentTimeMillis() + (expiresIn - 60) * 1000L; // renew 1 min earlier

            return cachedToken;
        } catch (Exception e) {
            throw new RuntimeException("Failed to get admin token from Keycloak", e);
        }
    }
}
