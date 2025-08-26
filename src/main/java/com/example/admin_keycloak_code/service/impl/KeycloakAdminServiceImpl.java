package com.example.admin_keycloak_code.service.impl;

import com.example.admin_keycloak_code.model.KeycloakConfig;
import com.example.admin_keycloak_code.service.KeycloakAdminService;
import com.example.admin_keycloak_code.store.ClientTokenStore;
import com.example.admin_keycloak_code.util.KeycloakTokenUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KeycloakAdminServiceImpl implements KeycloakAdminService {

    private static final Logger log = LoggerFactory.getLogger(KeycloakAdminServiceImpl.class);

    private final KeycloakConfig config;
    private final KeycloakTokenUtil tokenUtil;
    private final ClientTokenStore tokenStore;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // Get admin bearer token
    private String getAdminToken() {
        return tokenUtil.getAdminToken();
    }

    // Get cached client token
    private String getClientToken(String realm) {
        return tokenStore.getToken(realm);
    }

    @Override
    public Map<String, Object> getToken(String username, String password, String clientId, String clientSecret, String realm) {
        String tokenUrl = config.getBaseUrl() + "/realms/" + realm + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "password");
        formData.add("client_id", clientId);
        if (clientSecret != null && !clientSecret.isEmpty()) {
            formData.add("client_secret", clientSecret);
        }
        formData.add("username", username);
        formData.add("password", password);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(formData, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(tokenUrl, HttpMethod.POST, request, String.class);
            System.out.println("return" + objectMapper.readValue(response.getBody(), new TypeReference<Map<String, Object>>() {}));
            return objectMapper.readValue(response.getBody(), new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("Failed to get token from Keycloak", e);
            throw new RuntimeException("Failed to get token from Keycloak", e);
        }
    }

    // === Realm ===
    @Override
    public void createRealm(String realmName, String token) {
        String url = config.getBaseUrl() + "/admin/realms";

        Map<String, Object> body = Map.of(
                "realm", realmName,
                "enabled", true
        );



        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);  // use the passed token here

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Failed to create realm: status={}, body={}", response.getStatusCode(), response.getBody());
            throw new RuntimeException("Failed to create realm: " + response.getStatusCode() + " " + response.getBody());
        }
    }


    @Override
    public List<Map<String, Object>> getAllRealms(String token) {
        String url = config.getBaseUrl() + "/admin/realms";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        try {
            return objectMapper.readValue(response.getBody(), new TypeReference<>() {});
        } catch (Exception e) {
            log.error("Failed to parse realms list", e);
            throw new RuntimeException("Failed to parse realms list", e);
        }
    }

    // === Client ===
    @Override
    public void createClient(String realm, String clientId, boolean isPublicClient ,String token) {
        String url = config.getBaseUrl() + "/admin/realms/" + realm + "/clients";

        Map<String, Object> body = new HashMap<>();
        body.put("clientId", clientId);
        body.put("enabled", true);
        body.put("protocol", "openid-connect");
        body.put("publicClient", isPublicClient);

        log.info("Using passed admin token: {}", token);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Failed to create client: status={}, body={}", response.getStatusCode(), response.getBody());
            throw new RuntimeException("Failed to create client: " + response.getStatusCode() + " " + response.getBody());
        }
    }

    @Override
    public List<Map<String, Object>> getAllClients(String realm, String token) {
        String url = config.getBaseUrl() + "/admin/realms/" + realm + "/clients";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        try {
            return objectMapper.readValue(response.getBody(), new TypeReference<>() {});
        } catch (Exception e) {
            log.error("Failed to parse clients list", e);
            throw new RuntimeException("Failed to parse clients list", e);
        }
    }

    // === User ===
    @Override
    public String createUser(String realm,String token, Map<String, Object> userPayload) {
        String url = config.getBaseUrl() + "/admin/realms/" + realm + "/users";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        try {
            userPayload.put("emailVerified", true);
            userPayload.put("enabled", true);
            String jsonBody = objectMapper.writeValueAsString(userPayload);
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("Failed to create user: status={}, body={}", response.getStatusCode(), response.getBody());
                throw new RuntimeException("Failed to create user: " + response.getStatusCode() + " " + response.getBody());
            }

            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to create user", e);
            throw new RuntimeException("Failed to create user", e);
        }
    }

    @Override
    public List<Map<String, Object>> getAllUsers(String realm, String token) {
        String url = config.getBaseUrl() + "/admin/realms/" + realm + "/users";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        try {
            return objectMapper.readValue(response.getBody(), new TypeReference<>() {});
        } catch (Exception e) {
            log.error("Failed to parse users list", e);
            throw new RuntimeException("Failed to parse users list", e);
        }
    }

    // === Roles ===

    @Override
    public void createClientRole(String realm, String clientId, String clientSecret, String roleName,String token) {
        try {
//            String accessToken = getClientCredentialsToken(realm, clientId, clientSecret);
            String clientUUID = getClientUUID(realm, clientId, token);

            String roleUrl = config.getBaseUrl() + "/admin/realms/" + realm + "/clients/" + clientUUID + "/roles";

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            System.out.println("clientrole token" + token);
            Map<String, String> rolePayload = Map.of(
                    "name", roleName,
                    "description", "Role for client " + clientId
            );

            String jsonBody = objectMapper.writeValueAsString(rolePayload);
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(roleUrl, HttpMethod.POST, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("Failed to create client role: status={}, body={}", response.getStatusCode(), response.getBody());
                throw new RuntimeException("Failed to create client role: " + response.getStatusCode() + " " + response.getBody());
            }
        } catch (Exception e) {
            log.error("Failed to create client role", e);
            throw new RuntimeException("Failed to create client role", e);
        }
    }


    @Override
    public void createRealmRole(String realm, String roleName, String clientId, String adminToken) {
        try {
            // Step 1: Fetch client secret (kept for your other logic, even if not needed here)
            String clientSecret = getClientSecret(realm, clientId, adminToken);
            log.info("Fetched client secret for '{}': {}****", clientId,
                    clientSecret != null && clientSecret.length() > 4
                            ? clientSecret.substring(0, 4) : "N/A");

            // Step 2: Check if the realm role already exists
            if (roleExists(realm, roleName, adminToken)) {
                log.info("Role '{}' already exists in realm '{}'", roleName, realm);
                return;
            }

            // Step 3: Create the realm role using admin token
            String url = String.format("%s/admin/realms/%s/roles", config.getBaseUrl(), realm);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken); // Only admin token needed here
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> rolePayload = Map.of(
                    "name", roleName,
                    "description", "Realm-level role created dynamically"
            );

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(rolePayload, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Realm role '{}' created successfully in realm '{}'", roleName, realm);
            } else {
                throw new RuntimeException("Failed to create realm role: " +
                        response.getStatusCode() + " " + response.getBody());
            }

        } catch (Exception e) {
            log.error("Error creating realm role '{}' in realm '{}'", roleName, realm, e);
            throw new RuntimeException("Failed to create realm role", e);
        }
    }

    @Override
    public List<Map<String, Object>> getAllRoles(String realm, String clientId, String token) {
        String clientUUID = getClientUUID(realm, clientId, token);
        String url = config.getBaseUrl() + "/admin/realms/" + realm + "/clients/" + clientUUID + "/roles";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        try {
            return objectMapper.readValue(response.getBody(), new TypeReference<>() {});
        } catch (Exception e) {
            log.error("Failed to parse roles", e);
            throw new RuntimeException("Failed to parse roles", e);
        }
    }

    // === Role Assignment ===

    @Override
    public void assignClientRoleToUser(String realm, String userId, String clientId, String roleId, String roleName,String token) {
        // Use client UUID here instead of clientId string
        String clientUUID = getClientUUID(realm, clientId, token);

        String url = config.getBaseUrl() + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/clients/" + clientUUID;

        List<Map<String, Object>> roles = List.of(
                Map.of("id", roleId, "name", roleName)
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<List<Map<String, Object>>> entity = new HttpEntity<>(roles, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Failed to assign client role: status={}, body={}", response.getStatusCode(), response.getBody());
            throw new RuntimeException("Failed to assign client role: " + response.getStatusCode() + " " + response.getBody());
        }
    }

    // ====== Utility Methods ======

    private String getClientUUID(String realm, String clientId, String token) {
        String url = config.getBaseUrl() + "/admin/realms/" + realm + "/clients?clientId=" + clientId;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        try {
            List<Map<String, Object>> clients = objectMapper.readValue(response.getBody(), new TypeReference<>() {});
            if (clients.isEmpty()) throw new RuntimeException("Client not found: " + clientId);
            return (String) clients.get(0).get("id");
        } catch (Exception e) {
            log.error("Failed to extract client UUID", e);
            throw new RuntimeException("Failed to extract client UUID", e);
        }
    }

    private boolean roleExists(String realm, String roleName, String adminToken) {
        try {
            String url = String.format("%s/admin/realms/%s/roles/%s",
                    config.getBaseUrl(), realm, roleName);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return response.getStatusCode().is2xxSuccessful();

        } catch (HttpClientErrorException.NotFound e) {
            return false; // Role doesn't exist
        } catch (Exception e) {
            throw new RuntimeException("Failed to check role existence", e);
        }
    }

    private String getClientCredentialsToken(String realm, String clientId, String clientSecret) {
        String tokenUrl = config.getBaseUrl() + "/realms/" + realm + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "client_credentials");
        formData.add("client_id", clientId);
        formData.add("client_secret", clientSecret);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(formData, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(tokenUrl, HttpMethod.POST, request, String.class);
            JsonNode jsonNode = objectMapper.readTree(response.getBody());
            return jsonNode.get("access_token").asText();
        } catch (Exception e) {
            log.error("Failed to get client credentials token", e);
            throw new RuntimeException("Failed to get client credentials token", e);
        }
    }

//    get puublic client secret

    public String getClientSecret(String realm, String clientId, String adminToken) {
        try {
            // Get client UUID first
            String clientUrl = String.format("%s/admin/realms/%s/clients?clientId=%s",
                    config.getBaseUrl(), realm, clientId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(clientUrl, HttpMethod.GET, entity, String.class);
            JsonNode clientArray = objectMapper.readTree(response.getBody());

            if (clientArray.isEmpty()) {
                throw new RuntimeException("Client not found: " + clientId);
            }

            String clientUuid = clientArray.get(0).get("id").asText();

            // Now get client secret
            String secretUrl = String.format("%s/admin/realms/%s/clients/%s/client-secret",
                    config.getBaseUrl(), realm, clientUuid);

            ResponseEntity<String> secretResponse = restTemplate.exchange(secretUrl, HttpMethod.GET, entity, String.class);
            JsonNode secretNode = objectMapper.readTree(secretResponse.getBody());

            return secretNode.get("value").asText();

        } catch (Exception e) {
            log.error("Failed to fetch client secret for '{}'", clientId, e);
            throw new RuntimeException("Failed to fetch client secret", e);
        }
    }
}
