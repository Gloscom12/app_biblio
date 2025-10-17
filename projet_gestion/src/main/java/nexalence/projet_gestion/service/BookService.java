package nexalence.projet_gestion.service;

import nexalence.projet_gestion.entity.Book;
import nexalence.projet_gestion.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // ✅ Liste tous les livres
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // ✅ Récupère un livre ou lève une exception si non trouvé
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Livre introuvable avec l'id : " + id));
    }

    // ✅ Crée ou met à jour un livre
    public Book saveBook(Book book) {
        return bookRepository.save(book);
    }

    // ✅ Met à jour un livre existant
    public Book updateBook(Long id, Book bookDetails) {
        Book existingBook = getBookById(id);
        existingBook.setTitre(bookDetails.getTitre());
        existingBook.setAuteur(bookDetails.getAuteur());
        existingBook.setDisponible(bookDetails.isDisponible());
        return bookRepository.save(existingBook);
    }

    // ✅ Supprime un livre et indique si la suppression a réussi
    public boolean deleteBook(Long id) {
        if (bookRepository.existsById(id)) {
            bookRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
