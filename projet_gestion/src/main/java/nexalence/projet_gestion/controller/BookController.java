package nexalence.projet_gestion.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import nexalence.projet_gestion.entity.Book;
import nexalence.projet_gestion.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "📚 Livres", description = "API complète de gestion des livres - Opérations CRUD")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(
            summary = "📖 Lister tous les livres",
            description = "Récupère la liste complète de tous les livres disponibles dans la bibliothèque avec leurs informations détaillées."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Liste des livres récupérée avec succès"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "❌ Erreur serveur interne lors du chargement des livres"
            )
    })
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @Operation(
            summary = "🔍 Récupérer un livre par ID",
            description = "Retrouve un livre spécifique en utilisant son identifiant unique."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Livre trouvé et retourné avec succès"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "❌ Livre non trouvé - L'ID spécifié n'existe pas"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "❌ ID invalide - Format d'ID incorrect"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        return ResponseEntity.ok(book);
    }

    @Operation(
            summary = "➕ Ajouter un nouveau livre",
            description = "Crée un nouveau livre dans la bibliothèque avec les informations fournies."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Livre créé avec succès"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "❌ Données invalides - Vérifiez les champs obligatoires"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "❌ Conflit - Un livre avec le même titre existe déjà"
            )
    })
    @PostMapping
    public ResponseEntity<Book> saveBook(
            @RequestBody(description = "Données du livre à créer", required = true)
            @org.springframework.web.bind.annotation.RequestBody Book book) {
        Book savedBook = bookService.saveBook(book);
        return ResponseEntity.ok(savedBook);
    }

    @Operation(
            summary = "✏️ Modifier un livre existant",
            description = "Met à jour les informations d'un livre existant identifié par son ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "✅ Livre modifié avec succès"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "❌ Livre non trouvé - Impossible de modifier un livre inexistant"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "❌ Données invalides - Vérifiez les champs obligatoires"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<Book> update(
            @Parameter(description = "ID du livre à modifier", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Nouvelles données du livre", required = true)
            @org.springframework.web.bind.annotation.RequestBody Book bookDetails) {
        Book existingBook = bookService.getBookById(id);
        existingBook.setTitre(bookDetails.getTitre());
        existingBook.setAuteur(bookDetails.getAuteur());
        existingBook.setDisponible(bookDetails.isDisponible());
        Book updatedBook = bookService.saveBook(existingBook);
        return ResponseEntity.ok(updatedBook);
    }

    @Operation(
            summary = "🗑️ Supprimer un livre",
            description = "Supprime définitivement un livre de la bibliothèque en utilisant son ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "✅ Livre supprimé avec succès - Aucun contenu retourné"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "❌ Livre non trouvé - Impossible de supprimer un livre inexistant"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "❌ ID invalide - Format d'ID incorrect"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "ID du livre à supprimer", required = true)
            @PathVariable Long id) {
        boolean deleted = bookService.deleteBook(id);
        if (deleted) {
            return ResponseEntity.noContent().build(); // 204 : suppression réussie
        } else {
            return ResponseEntity.notFound().build();  // 404 : livre introuvable
        }
    }
}