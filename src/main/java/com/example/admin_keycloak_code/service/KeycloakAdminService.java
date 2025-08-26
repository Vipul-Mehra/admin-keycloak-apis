package com.example.admin_keycloak_code.service;

import java.util.List;
import java.util.Map;

public interface KeycloakAdminService {

    // token

    Map<String, Object> getToken(String username, String password, String clientId, String clientSecret, String realm);



    // Realm APIs
    void createRealm(String realmName, String token);

//    void createRealm(String realmName);
    List<Map<String, Object>> getAllRealms(String token);

    // Client APIs
    void createClient(String realm, String clientId, boolean isPublicClient, String token);
    List<Map<String, Object>> getAllClients(String realm, String token);

    // User APIs
    String createUser(String realm,String token, Map<String, Object> userPayload);
    List<Map<String, Object>> getAllUsers(String realm,String token);

    // Role APIs
    void createClientRole(String realm, String clientId, String clientSecret, String roleName,String token);
    void createRealmRole(String realm, String roleName, String clientId, String token);

    List<Map<String, Object>> getAllRoles(String realm, String clientId,String token);

    // Role Assignment APIs
    void assignClientRoleToUser(String realm, String userId, String clientId, String roleId, String roleName,String token);

    String getClientSecret(String realm, String clientId, String token);
}
