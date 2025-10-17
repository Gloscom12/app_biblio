package nexalence.projet_gestion.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nexalence.projet_gestion.security.JwtUtils;
import nexalence.projet_gestion.entity.User;
import nexalence.projet_gestion.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "🔐 Authentification", description = "Endpoints pour l'enregistrement, connexion et gestion des utilisateurs")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    @Operation(
            summary = "📝 Enregistrer un nouvel utilisateur",
            description = "Crée un nouvel utilisateur dans le système avec un nom d'utilisateur unique et un mot de passe chiffré. Le rôle par défaut est 'USER'."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Utilisateur créé avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(example = "{\"message\": \"Utilisateur enregistré avec succès\"}"))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "❌ Nom d'utilisateur déjà existant",
                    content = @Content(mediaType = "application/json", schema = @Schema(example = "{\"error\": \"Utilisateur déjà existant\"}"))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "❌ Erreur serveur interne"
            )
    })
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody(description = "Données de l'utilisateur à créer", required = true)
            @org.springframework.web.bind.annotation.RequestBody User user) {

        try {
            // ✅ Logs détaillés pour debug
            log.info("📥 Tentative d'inscription - Username: {}, Role reçu: {}",
                    user.getUsername(), user.getRole());

            // ✅ Validation du username
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("error", "Le nom d'utilisateur est obligatoire");
                return ResponseEntity.badRequest().body(response);
            }

            // ✅ Vérification si l'utilisateur existe déjà
            if (userRepository.findByUsername(user.getUsername()) != null) {
                Map<String, String> response = new HashMap<>();
                response.put("error", "Utilisateur déjà existant");
                return ResponseEntity.badRequest().body(response);
            }

            // ✅ Validation et valeur par défaut pour le rôle
            if (user.getRole() == null || user.getRole().trim().isEmpty()) {
                user.setRole("USER");
                log.info("🔄 Rôle non fourni, attribution du rôle par défaut: USER");
            } else if (!user.getRole().equals("USER") && !user.getRole().equals("ADMIN")) {
                Map<String, String> response = new HashMap<>();
                response.put("error", "Rôle invalide. Les rôles autorisés sont: USER, ADMIN");
                return ResponseEntity.badRequest().body(response);
            }

            // ✅ Validation du mot de passe
            if (user.getPassword() == null || user.getPassword().length() < 4) {
                Map<String, String> response = new HashMap<>();
                response.put("error", "Le mot de passe doit contenir au moins 4 caractères");
                return ResponseEntity.badRequest().body(response);
            }

            // ✅ Chiffrement du mot de passe et sauvegarde
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            User savedUser = userRepository.save(user);

            // ✅ Log de confirmation
            log.info("✅ Utilisateur créé avec succès - ID: {}, Username: {}, Role: {}",
                    savedUser.getId(), savedUser.getUsername(), savedUser.getRole());

            // ✅ Réponse de succès
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Utilisateur enregistré avec succès");
            response.put("username", savedUser.getUsername());
            response.put("role", savedUser.getRole());
            response.put("id", savedUser.getId());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            // ✅ Gestion d'erreur améliorée
            log.error("❌ Erreur lors de l'enregistrement: {}", e.getMessage(), e);

            Map<String, String> response = new HashMap<>();
            response.put("error", "Erreur lors de la création du compte: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(
            summary = "🔑 Connexion utilisateur",
            description = "Authentifie un utilisateur avec son nom d'utilisateur et mot de passe. Retourne un token JWT valide pour les requêtes suivantes."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Connexion réussie",
                    content = @Content(mediaType = "application/json", schema = @Schema(example = """
                {
                    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                    "type": "Bearer",
                    "message": "Connexion réussie"
                }
            """))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "❌ Identifiants invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(example = "{\"error\": \"Identifiants invalides\"}"))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "❌ Données de connexion manquantes"
            )
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody(description = "Credentials de connexion", required = true)
            @org.springframework.web.bind.annotation.RequestBody User user) {

        try {
            log.info("🔐 Tentative de connexion - Username: {}", user.getUsername());

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));

            if (authentication.isAuthenticated()) {
                String token = jwtUtils.generateJwtToken(user.getUsername());

                // ✅ Récupérer l'utilisateur pour avoir son rôle
                User loggedInUser = userRepository.findByUsername(user.getUsername());

                log.info("✅ Connexion réussie - Username: {}, Role: {}", user.getUsername(), loggedInUser.getRole());

                Map<String, Object> authData = new HashMap<>();
                authData.put("token", token);
                authData.put("type", "Bearer");
                authData.put("message", "Connexion réussie");
                authData.put("username", user.getUsername());
                authData.put("role", loggedInUser.getRole());

                return ResponseEntity.ok(authData);
            }

            Map<String, String> response = new HashMap<>();
            response.put("error", "Identifiants invalides");
            return ResponseEntity.badRequest().body(response);

        } catch (AuthenticationException e) {
            log.error("❌ Erreur d'authentification pour l'utilisateur {}: {}", user.getUsername(), e.getMessage());
            Map<String, String> response = new HashMap<>();
            response.put("error", "Identifiants invalides");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    @Operation(
            summary = "👥 Lister tous les utilisateurs",
            description = "Récupère la liste complète de tous les utilisateurs enregistrés dans le système. Nécessite des privilèges ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Liste des utilisateurs récupérée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(example = """
                [
                    {
                        "id": 1,
                        "username": "admin",
                        "role": "ADMIN"
                    },
                    {
                        "id": 2,
                        "username": "user1",
                        "role": "USER"
                    }
                ]
            """))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "❌ Accès refusé - Privilèges insuffisants"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "❌ Erreur serveur interne"
            )
    })
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        log.info("📋 Récupération de la liste des utilisateurs");
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }
}