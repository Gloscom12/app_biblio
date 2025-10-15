package nexalence.projet_gestion.controller;

import nexalence.projet_gestion.entity.Produit;
import nexalence.projet_gestion.repository.ProduitRepository;
import nexalence.projet_gestion.service.ProduitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;



@RestController
@RequestMapping("/api/produits")
@CrossOrigin(origins =  "http://localhost:3000") // pour autoriser le front-end à accéder à l’API
public class ProduitController {

    @Autowired
    private ProduitService produitService;

    // Ajouter un produit


        @Value("${file.upload-dir}")
        private String uploadDir;

        @Autowired
        private ProduitRepository produitRepository;

        @PostMapping
        public ResponseEntity<?> addProduct(
                @RequestParam String nom,
                @RequestParam String categorie,
                @RequestParam int quantite,
                @RequestParam double prix,
                @RequestParam(required = false) MultipartFile imageUrl
        ) {
            Produit produit = new Produit();
            produit.setNom(nom);
            produit.setCategorie(categorie);
            produit.setQuantite(quantite);
            produit.setPrix(prix);

            if (imageUrl != null && !imageUrl.isEmpty()) {
                try {
                    // 📁 1️⃣ Créer le répertoire local de stockage s’il n’existe pas
                    Path path = Paths.get("C:\\xampp\\htdocs\\img");
                    if (!Files.exists(path)) {
                        Files.createDirectories(path);
                    }

                    // 🏷️ 2️⃣ Générer un nom unique pour l’image
                    String fileName = UUID.randomUUID().toString() + "-" + imageUrl.getOriginalFilename();
                    Path filePath = path.resolve(fileName);

                    // 💾 3️⃣ Sauvegarder le fichier sur ton disque local
                    Files.copy(imageUrl.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                    // 🌐 4️⃣ Générer une URL publique (accessible depuis Flutter)
                    // ⚠️ Mets ton adresse IP locale (celle que Flutter utilise pour appeler ton backend)
                    String baseUrl = "C:\\xampp\\htdocs\\img";
                    String publicUrl = baseUrl + fileName;

                    // 🖼️ 5️⃣ Enregistrer l’URL publique dans l’entité
                    produit.setImageUrl(fileName);

                } catch (IOException e) {
                    return ResponseEntity
                            .status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Erreur lors de la sauvegarde de l’image: " + e.getMessage());
                }
            }


            Produit savedProduit = produitRepository.save(produit);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedProduit);
        }//



    // Modifier un produit
    @PutMapping("/{id}")
    public Produit modifierProduit(@PathVariable Long id, @RequestBody Produit produit) {
        return produitService.modifierProduit(id, produit);
    }

    // Supprimer un produit
    @DeleteMapping("/{id}")
    public String supprimerProduit(@PathVariable Long id) {
        produitService.supprimerProduit(id);
        return "Produit supprimé avec succès ✅";
    }

    // Lister tous les produits
    @GetMapping
    public List<Produit> getAllProduits() {
        return produitService.getAllProduits();
    }

    // Obtenir un produit par ID
    @GetMapping("/{id}")
    public Optional<Produit> getProduitById(@PathVariable Long id) {
        return produitService.getProduitById(id);
    }
}

