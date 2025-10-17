package nexalence.projet_gestion.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.Parameter;
import nexalence.projet_gestion.entity.Loan;
import nexalence.projet_gestion.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/loans")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "📅 Emprunts", description = "API complète de gestion des emprunts - Opérations CRUD")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @Operation(
            summary = "📋 Lister tous les emprunts",
            description = "Récupère la liste complète de tous les emprunts enregistrés dans le système avec leurs détails complets (livre, utilisateur, dates)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Liste des emprunts récupérée avec succès"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "❌ Erreur serveur interne lors du chargement des emprunts"
            )
    })
    @GetMapping
    public ResponseEntity<List<Loan>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @Operation(
            summary = "➕ Créer un nouvel emprunt",
            description = "Enregistre un nouvel emprunt dans le système. Associe un livre à un utilisateur avec des dates d'emprunt et de retour."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Emprunt créé avec succès"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "❌ Données invalides - Vérifiez les champs obligatoires (livre, utilisateur, date d'emprunt)"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "❌ Livre ou utilisateur non trouvé"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "❌ Conflit - Le livre n'est pas disponible ou l'utilisateur a déjà emprunté ce livre"
            )
    })
    @PostMapping
    public ResponseEntity<Loan> createLoan(
            @RequestBody(description = "Données du nouvel emprunt", required = true)
            @org.springframework.web.bind.annotation.RequestBody Loan loan) {
        Loan savedLoan = loanService.saveLoan(loan);
        return ResponseEntity.ok(savedLoan);
    }

    @Operation(
            summary = "✏️ Mettre à jour un emprunt existant",
            description = "Modifie les informations d'un emprunt existant identifié par son ID. Permet de changer le livre, l'utilisateur ou les dates."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Emprunt mis à jour avec succès"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "❌ Emprunt non trouvé - L'ID spécifié n'existe pas"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "❌ Données invalides - Vérifiez les champs obligatoires"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<Loan> updateLoan(
            @Parameter(description = "ID de l'emprunt à modifier", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Nouvelles données de l'emprunt", required = true)
            @org.springframework.web.bind.annotation.RequestBody Loan loanDetails) {
        Loan existingLoan = loanService.getLoanById(id);
        existingLoan.setBook(loanDetails.getBook());
        existingLoan.setUser(loanDetails.getUser());
        existingLoan.setDateEmprunt(loanDetails.getDateEmprunt());
        existingLoan.setDateRetour(loanDetails.getDateRetour());
        Loan updatedLoan = loanService.saveLoan(existingLoan);
        return ResponseEntity.ok(updatedLoan);
    }

    @Operation(
            summary = "🗑️ Supprimer un emprunt",
            description = "Supprime définitivement un emprunt du système. Cette action est irréversible et libère le livre associé."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Emprunt supprimé avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(example = "{\"message\": \"Emprunt supprimé avec succès!\"}"))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "❌ Emprunt non trouvé - Impossible de supprimer un emprunt inexistant"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "❌ ID invalide - Format d'ID incorrect"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteLoan(
            @Parameter(description = "ID de l'emprunt à supprimer", required = true)
            @PathVariable Long id) {
        loanService.deleteLoan(id);
        return ResponseEntity.ok("Emprunt supprimé avec succès!");
    }
}