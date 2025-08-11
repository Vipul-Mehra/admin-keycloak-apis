package com.example.admin_keycloak_code.service;

import java.util.List;
import java.util.Map;

public interface KeycloakAdminService {

    // token

    Map<String, Object> getToken(String username, String password, String clientId, String clientSecret, String realm);



    // Realm APIs
    void createRealm(String realmName, String token);

//    void createRealm(String realmName);
    List<Map<String, Object>> getAllRealms();

    // Client APIs
    void createClient(String realm, String clientId, boolean isPublicClient);
    List<Map<String, Object>> getAllClients(String realm);

    // User APIs
    String createUser(String realm, Map<String, Object> userPayload);
    List<Map<String, Object>> getAllUsers(String realm);

    // Role APIs
    void createClientRole(String realm, String clientId, String clientSecret, String roleName);
    void createRealmRole(String realm, String clientId, String clientSecret, String roleName);
    List<Map<String, Object>> getAllRoles(String realm, String clientId);

    // Role Assignment APIs
    void assignClientRoleToUser(String realm, String userId, String clientId, String roleId, String roleName);
}
