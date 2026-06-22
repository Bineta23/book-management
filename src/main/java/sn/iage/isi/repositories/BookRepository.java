package sn.iage.isi.repositories;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EntityTransaction;
import sn.iage.isi.entities.Book;

import sn.iage.isi.repositories.JpaUtil;

import java.util.List;

public class BookRepository {

    EntityManager em = JpaUtil.getEntityManager();

    // =========================
    // CREATE
    // =========================
    public Book createBook(Book book) {
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            book.setIsbn(generateIsbn());

            // 🔥 IMPORTANT (fix erreur)
            book.setUserCreated("admin");
            book.setUserUpdated("admin");

            em.persist(book);
            tx.commit();
            return book;

        } catch (Exception e) {
            tx.rollback();
            throw e;
        }
    }

    // =========================
    // LIST ALL
    // =========================
    public List<Book> listAllBooks() {
        return em.createQuery(
                "SELECT b FROM Book b ORDER BY b.title ASC",
                Book.class
        ).getResultList();
    }

    // =========================
    // FIND BY ID
    // =========================
    public Book findBookById(int id) {
        Book book = em.find(Book.class, id);
        if (book == null)
            throw new EntityNotFoundException("Book not found");
        return book;
    }

    // =========================
    // FIND BY ISBN
    // =========================
    public Book findBookByIsbn(String isbn) {
        return em.createQuery(
                        "SELECT b FROM Book b WHERE b.isbn = :isbn",
                        Book.class
                )
                .setParameter("isbn", isbn)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    // =========================
    // UPDATE
    // =========================
    public Book updateBook(int id, Book newBook) {
        EntityTransaction tx = em.getTransaction();

        Book book = findBookById(id);

        book.setTitle(newBook.getTitle());
        book.setAuthor(newBook.getAuthor());
        book.setPublicationYear(newBook.getPublicationYear());
        book.setCountPages(newBook.getCountPages());
        book.setCategory(newBook.getCategory());

        try {
            tx.begin();
            em.merge(book);
            tx.commit();
        } catch (Exception e) {
            tx.rollback();
        }

        return book;
    }

    // =========================
    // DELETE
    // =========================
    public void deleteBook(int id) {
        EntityTransaction tx = em.getTransaction();

        Book book = findBookById(id);

        try {
            tx.begin();
            em.remove(book);
            tx.commit();
        } catch (Exception e) {
            tx.rollback();
        }
    }

    // =========================
    // BOOKS BY CATEGORY
    // =========================
    public List<Book> listBooksByCategory(String categoryName) {
        return em.createQuery(
                        "SELECT b FROM Book b WHERE LOWER(b.category.name) = :cat ORDER BY b.title",
                        Book.class
                )
                .setParameter("cat", categoryName.toLowerCase())
                .getResultList();
    }

    // =========================
    // SEARCH BY TITLE
    // =========================
    public List<Book> searchBooksByTitle(String keyword) {
        return em.createQuery(
                        "SELECT b FROM Book b WHERE LOWER(b.title) LIKE :kw",
                        Book.class
                )
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }

    // =========================
    // SEARCH BY AUTHOR
    // =========================
    public List<Book> searchBooksByAuthor(String keyword) {
        return em.createQuery(
                        "SELECT b FROM Book b WHERE LOWER(b.author) LIKE :kw",
                        Book.class
                )
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }

    // =========================
    // SEARCH AFTER YEAR
    // =========================
    public List<Book> searchBooksAfterYear(int year) {
        return em.createQuery(
                        "SELECT b FROM Book b WHERE b.publicationYear > :year",
                        Book.class
                )
                .setParameter("year", year)
                .getResultList();
    }

    // =========================
    // COUNT BY CATEGORY
    // =========================
    public Long countBooksByCategory(String categoryName) {
        return em.createQuery(
                        "SELECT COUNT(b) FROM Book b WHERE LOWER(b.category.name) = :cat",
                        Long.class
                )
                .setParameter("cat", categoryName.toLowerCase())
                .getSingleResult();
    }

    // =========================
    // COUNT ALL BOOKS
    // =========================
    public Long countAllBooks() {
        return em.createQuery(
                "SELECT COUNT(b) FROM Book b",
                Long.class
        ).getSingleResult();
    }

    // =========================
    // ISBN GENERATOR
    // =========================
    private String generateIsbn() {
        String[] prefixes = {"978", "979"};
        java.util.Random random = new java.util.Random();

        String prefix = prefixes[random.nextInt(2)];
        String group = String.valueOf(random.nextInt(2));
        String publisher = String.format("%04d", random.nextInt(10000));
        String title = String.format("%04d", random.nextInt(10000));

        String base = prefix + group + publisher + title;
        int checkDigit = computeIsbn13CheckDigit(base);

        return String.format("%s-%s-%s-%s-%d",
                prefix, group, publisher, title, checkDigit);
    }

    private int computeIsbn13CheckDigit(String base12) {
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = Character.getNumericValue(base12.charAt(i));
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        int remainder = sum % 10;
        return (remainder == 0) ? 0 : 10 - remainder;
    }
}