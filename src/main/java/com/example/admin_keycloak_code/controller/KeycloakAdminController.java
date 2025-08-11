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
    public ResponseEntity<List<Map<String, Object>>> getRealms() {
        return ResponseEntity.ok(adminService.getAllRealms());
    }

    // Client APIs

    @PostMapping("/clients")
    public ResponseEntity<Void> createClient(
            @RequestParam String realm,
            @RequestParam String clientId,
            @RequestParam boolean publicClient) {
        adminService.createClient(realm, clientId, publicClient);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/clients")
    public ResponseEntity<List<Map<String, Object>>> getClients(@RequestParam String realm) {
        return ResponseEntity.ok(adminService.getAllClients(realm));
    }

    // User APIs

    @PostMapping("/users")
    public ResponseEntity<String> createUser(@RequestParam String realm, @RequestBody Map<String, Object> userPayload) {
        String response = adminService.createUser(realm, userPayload);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getUsers(@RequestParam String realm) {
        return ResponseEntity.ok(adminService.getAllUsers(realm));
    }

    // Role APIs

    @PostMapping("/roles/client")
    public ResponseEntity<Void> createClientRole(
            @RequestParam String realm,
            @RequestParam String clientId,
            @RequestParam String clientSecret,
            @RequestParam String roleName) {
        adminService.createClientRole(realm, clientId, clientSecret, roleName);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/roles/realm")
    public ResponseEntity<Void> createRealmRole(
            @RequestParam String realm,
            @RequestParam String clientId,
            @RequestParam String clientSecret,
            @RequestParam String roleName) {
        adminService.createRealmRole(realm, clientId, clientSecret, roleName);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/roles")
    public ResponseEntity<List<Map<String, Object>>> getRoles(
            @RequestParam String realm,
            @RequestParam String clientId) {
        return ResponseEntity.ok(adminService.getAllRoles(realm, clientId));
    }

    // Role assignment

    @PostMapping("/roles/assign")
    public ResponseEntity<Void> assignClientRoleToUser(
            @RequestParam String realm,
            @RequestParam String userId,
            @RequestParam String clientId,
            @RequestParam String roleId,
            @RequestParam String roleName) {
        adminService.assignClientRoleToUser(realm, userId, clientId, roleId, roleName);
        return ResponseEntity.ok().build();
    }
}
