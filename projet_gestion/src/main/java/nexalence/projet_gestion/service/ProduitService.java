package nexalence.projet_gestion.service;

import nexalence.projet_gestion.entity.Produit;
import nexalence.projet_gestion.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProduitService {

    @Autowired
    private ProduitRepository produitRepository;

    // Ajouter un produit
    public Produit ajouterProduit(Produit produit) {
        return produitRepository.save(produit);
    }



    // Modifier un produit
    public Produit modifierProduit(Long id, Produit produit) {
        Produit existingProduit = produitRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Produit non trouvé avec id : " + id));

        existingProduit.setNom(produit.getNom());
        existingProduit.setPrix(produit.getPrix());
        existingProduit.setQuantite(produit.getQuantite());
        existingProduit.setCategorie(produit.getCategorie());
        existingProduit.setImageUrl(produit.getImageUrl());

        return produitRepository.save(existingProduit);
    }

    // Supprimer un produit
    public void supprimerProduit(Long id) {
        produitRepository.deleteById(id);
    }

    // Lister tous les produits
    public List<Produit> getAllProduits() {
        return produitRepository.findAll();
    }

    // Trouver un produit par ID
    public Optional<Produit> getProduitById(Long id) {
        return produitRepository.findById(id);
    }
}

