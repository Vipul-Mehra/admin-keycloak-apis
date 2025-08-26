package com.example.admin_keycloak_code.controller;

import com.example.admin_keycloak_code.service.KeycloakAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class KeycloakAdminController {

    private final KeycloakAdminService adminService;

    // Master Token

    @PostMapping("/get-admin-token")
    public ResponseEntity<Map<String, Object>> getAdminToken(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String clientId,
            @RequestParam(required = false) String clientSecret,
            @RequestParam String realm) {

        Map<String, Object> tokenResponse = adminService.getToken(username, password, clientId, clientSecret, realm);
        return ResponseEntity.ok(tokenResponse);
    }

    // Realm APIss

    @PostMapping("/create-realm")
    public ResponseEntity<String> createRealm(
            @RequestParam String realmName,
            @RequestHeader("Authorization") String authorizationHeader) {

        // Extract token from header (remove "Bearer " prefix)
        String token = authorizationHeader.replace("Bearer ", "");

        adminService.createRealm(realmName, token);

        return ResponseEntity.ok("Realm created successfully");
    }

    @GetMapping("/realms")
    public ResponseEntity<List<Map<String, Object>>> getRealms(
            @RequestHeader("Authorization") String authorizationHeader) {

        // Remove "Bearer " prefix to get just the token
        String token = authorizationHeader.replace("Bearer ", "");
        return ResponseEntity.ok(adminService.getAllRealms(token));
    }
    // Client APIss

    @PostMapping("/clients")
    public ResponseEntity<String> createClient(
            @RequestParam String realm,
            @RequestParam String clientId,
            @RequestParam boolean publicClient,
            @RequestHeader("Authorization") String authorizationHeader) {

        // Extract token from header (remove "Bearer " prefix)
        String token = authorizationHeader.replace("Bearer ", "");
        adminService.createClient(realm, clientId, publicClient,token);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/clients")
    public ResponseEntity<List<Map<String, Object>>> getClients(@RequestParam String realm,
                                                                @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.replace("Bearer ", "");
        return ResponseEntity.ok(adminService.getAllRealms(token));
    }

    // User APIs

    @PostMapping("/users")
    public ResponseEntity<String> createUser(@RequestParam String realm, @RequestHeader("Authorization") String authorizationHeader, @RequestBody Map<String, Object> userPayload) {
        String token = authorizationHeader.replace("Bearer ", "");
        String response = adminService.createUser(realm,token, userPayload);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getUsers(@RequestParam String realm,@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.replace("Bearer ", "");
        return ResponseEntity.ok(adminService.getAllUsers(realm,token));
    }

    // Role APIs

    @PostMapping("/roles/client")
    public ResponseEntity<Void> createClientRole(
            @RequestParam String realm,
            @RequestParam String clientId,
            @RequestParam String clientSecret,
            @RequestParam String roleName,
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.replace("Bearer ", "");
        adminService.createClientRole(realm, clientId, clientSecret, roleName,token);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/roles/realm")
    public ResponseEntity<Map<String, Object>> createRealmRole(
            @RequestParam String realm,
            @RequestParam String roleName,
            @RequestParam String clientId,
            @RequestHeader("Authorization") String authorizationHeader) {

        String token = authorizationHeader.replaceFirst("(?i)^Bearer\\s+", "").trim();
        adminService.createRealmRole(realm, roleName, clientId, token);

        return ResponseEntity.ok(Map.of(
                "message", "Realm role created successfully (if it did not already exist)",
                "realm", realm,
                "roleName", roleName,
                "clientId", clientId
        ));
    }




    @GetMapping("/roles")
    public ResponseEntity<List<Map<String, Object>>> getRoles(
            @RequestParam String realm,
            @RequestParam String clientId,
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.replaceFirst("(?i)^Bearer\\s+", "").trim();
        return ResponseEntity.ok(adminService.getAllRoles(realm, clientId,token));
    }

    // Role assignment

    @PostMapping("/roles/assign")
    public ResponseEntity<Void> assignClientRoleToUser(
            @RequestParam String realm,
            @RequestParam String userId,
            @RequestParam String clientId,
            @RequestParam String roleId,
            @RequestParam String roleName,
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.replace("Bearer ", "");
        adminService.assignClientRoleToUser(realm, userId, clientId, roleId, roleName, token);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/client-secret")
    public ResponseEntity<String> getClientSecret(
            @RequestParam String realm,
            @RequestParam String clientId,
            @RequestHeader("Authorization") String authorizationHeader) {

        // Remove "Bearer " prefix from header
        String token = authorizationHeader.replaceFirst("(?i)^Bearer\\s+", "").trim();

        String secret = adminService.getClientSecret(realm, clientId, token);
        return ResponseEntity.ok(secret);
    }
}
