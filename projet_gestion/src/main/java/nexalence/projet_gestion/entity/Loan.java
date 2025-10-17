package nexalence.projet_gestion.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateEmprunt;
    private LocalDate dateRetour;

    // ✅ MODIFIEZ ICI - Garde user visible mais cache les données sensibles
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"password", "role", "books", "loans"})
    private User user;

    // ✅ MODIFIEZ ICI - Garde book visible mais cache les relations cycliques
    @ManyToOne
    @JoinColumn(name = "book_id")
    @JsonIgnoreProperties({"user", "loans"})
    private Book book;
}