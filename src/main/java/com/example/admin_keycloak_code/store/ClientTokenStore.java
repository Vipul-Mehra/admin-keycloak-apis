package com.example.admin_keycloak_code.store;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ClientTokenStore {

    // cache tokens per realm (simple map, extend with expiry if needed)
    private final Map<String, String> tokenMap = new ConcurrentHashMap<>();

    public String getToken(String realm) {
        // In production, you should check expiration and refresh tokens properly
        return tokenMap.get(realm);
    }

    public void storeToken(String realm, String token) {
        tokenMap.put(realm, token);
    }
}
