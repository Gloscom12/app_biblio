package nexalence.projet_gestion.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    // ✅ CORRECTION : Rôle avec valeur par défaut et validation
    @Column(nullable = false, length = 20)
    private String role = "USER";

    // ✅ Relations avec JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Book> books;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Loan> loans;

    // ✅ Constructeur pratique pour la création d'utilisateur
    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = (role != null && !role.trim().isEmpty()) ? role : "USER";
    }

    // ✅ Constructeur pour l'inscription sans rôle spécifié
    public User(String username, String password) {
        this(username, password, "USER");
    }

    // ✅ Méthode utilitaire pour vérifier le rôle
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    // ✅ Méthode utilitaire pour vérifier le rôle user
    public boolean isUser() {
        return "USER".equalsIgnoreCase(this.role);
    }
}