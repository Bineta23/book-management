//package sn.iage.isi.main;
//
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.EntityNotFoundException;
//import jakarta.persistence.EntityTransaction;
//import sn.iage.isi.entities.Category;
//import sn.iage.isi.repositories.JpaUtil;
//
//import java.util.List;
//
////TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
//// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
//public class Main {
//    public static void main(String[] args) {
//        CategoryRepository categoryRepository = new CategoryRepository();
//        for (Category c : categoryRepository.search("nou")){
//            System.out.println(c);
//        }
//    }
//
//    public static class CategoryRepository {
//        EntityManager em = JpaUtil.getEntityManager();
//
//        public Category create(Category category) {
//            EntityTransaction tx = em.getTransaction();
//            Category c = Category.builder()
//                    .name(category.getName())
//                    .state(Boolean.TRUE)
//                    .build();
//            c.setUserCreated("admin");
//            c.setUserUpdated("admin");
//            try {
//                tx.begin();      //Debut de transaction
//                em.persist(c);
//                tx.commit();     //Validation de transaction
//            }catch(Exception e) {
//                tx.rollback();   //Annulation de la transaction
//            }
//            return c;
//        }
//
//        public List<Category> getAll() {
//    //        return em
//    //                .createQuery("SELECT c FROM Category c ORDER BY c.name ASC", Category.class)
//    //                .getResultList();
//            return em.createNamedQuery("Category.findAll", Category.class).getResultList();
//        }
//
//        public Category getById(int id) {
//            Category category = em.find(Category.class, id);
//            if(category == null)
//                throw new EntityNotFoundException("Category not found");
//            return category;
//        }
//
//        public Category update(int id, Category newCategory) {
//            EntityTransaction tx = em.getTransaction();
//            Category cat = getById(id);
//            if(cat != null){
//                cat.setName(newCategory.getName());
//                cat.setState(newCategory.isState());
//                cat.setUserUpdated("user");
//                try{
//                    tx.begin();
//                    em.merge(cat);
//                    tx.commit();
//                }catch(Exception e) {
//                    tx.rollback();
//                }
//            }
//            return cat;
//        }
//
//        public void delete(int id) {
//            EntityTransaction tx = em.getTransaction();
//            Category c = getById(id);
//            try{
//                tx.begin();
//                em.remove(c);
//                tx.commit();
//            } catch (Exception e) {
//                tx.rollback();
//            }
//        }
//
//        public List<Category> search(String keyword) {
//            return em
//                    .createQuery("SELECT c FROM Category c WHERE LOWER(c.name) LIKE :kw ORDER BY c.name", Category.class)
//                    .setParameter("kw", "%" + keyword.toLowerCase() + "%")
//                    .getResultList();
//        }
//
//        public int countCategories() {
//            return em
//                    .createQuery("SELECT COUNT(c.id) FROM Category c", Integer.class)
//                    .getSingleResult();
//        }
//
//        public List<Category> searchActiveCategories() {
//            return em
//                    .createQuery("SELECT c FROM Category c WHERE c.state = true ORDER BY c.name", Category.class)
//                    .getResultList();
//        }
//    }
//}
package sn.iage.isi.main;

import sn.iage.isi.entities.Book;
import sn.iage.isi.entities.Category;
import sn.iage.isi.repositories.BookRepository;
import sn.iage.isi.repositories.CategoryRepository;

public class Main {

    public static void main(String[] args) {

        BookRepository bookRepository = new BookRepository();
        CategoryRepository categoryRepository = new CategoryRepository();

        // =========================
        // 1. CREATE CATEGORY
        // =========================
        Category category = new Category();
        category.setName("Informatique");

        Category savedCategory = categoryRepository.create(category);
        System.out.println("Category créée : " + savedCategory);

        // =========================
        // 2. CREATE BOOK
        // =========================
        Book book = new Book();
        book.setTitle("Java POO");
        book.setAuthor("Oracle");
        book.setPublicationYear(2024);
        book.setCountPages(350);
        book.setCategory(savedCategory);

        Book savedBook = bookRepository.createBook(book);
        System.out.println("Book créé : " + savedBook);

        // =========================
        // 3. LIST ALL BOOKS
        // =========================
        System.out.println("\n=== LISTE BOOKS ===");
        for (Book b : bookRepository.listAllBooks()) {
            System.out.println(b);
        }

        // =========================
        // 4. FIND BOOK BY ID
        // =========================
        System.out.println("\n=== FIND BY ID ===");
        Book foundById = bookRepository.findBookById(savedBook.getId());
        System.out.println(foundById);

        // =========================
        // 5. FIND BOOK BY ISBN
        // =========================
        System.out.println("\n=== FIND BY ISBN ===");
        Book foundByIsbn = bookRepository.findBookByIsbn(savedBook.getIsbn());
        System.out.println(foundByIsbn);

        // =========================
        // 6. SEARCH BY TITLE
        // =========================
        System.out.println("\n=== SEARCH TITLE 'java' ===");
        for (Book b : bookRepository.searchBooksByTitle("java")) {
            System.out.println(b);
        }

        // =========================
        // 7. SEARCH BY AUTHOR
        // =========================
        System.out.println("\n=== SEARCH AUTHOR 'oracle' ===");
        for (Book b : bookRepository.searchBooksByAuthor("oracle")) {
            System.out.println(b);
        }

        // =========================
        // 8. SEARCH AFTER YEAR
        // =========================
        System.out.println("\n=== BOOKS AFTER 2020 ===");
        for (Book b : bookRepository.searchBooksAfterYear(2020)) {
            System.out.println(b);
        }

        // =========================
        // 9. COUNT BOOKS
        // =========================
        System.out.println("\n=== COUNT ALL BOOKS ===");
        System.out.println(bookRepository.countAllBooks());

        System.out.println("\n=== COUNT BY CATEGORY ===");
        System.out.println(bookRepository.countBooksByCategory("Informatique"));

        // =========================
        // 10. UPDATE BOOK
        // =========================
        System.out.println("\n=== UPDATE BOOK ===");
        Book update = new Book();
        update.setTitle("Java Avancé");
        update.setAuthor("Oracle Team");
        update.setPublicationYear(2025);
        update.setCountPages(500);
        update.setCategory(savedCategory);

        Book updatedBook = bookRepository.updateBook(savedBook.getId(), update);
        System.out.println(updatedBook);

        // =========================
        // 11. DELETE BOOK
        // =========================
        System.out.println("\n=== DELETE BOOK ===");
        bookRepository.deleteBook(savedBook.getId());

        System.out.println("Book supprimé avec succès");

        // =========================
        // 12. FINAL LIST
        // =========================
        System.out.println("\n=== LISTE FINALE BOOKS ===");
        for (Book b : bookRepository.listAllBooks()) {
            System.out.println(b);
        }

        // =========================
        // 13. LIST BOOKS BY CATEGORY
        // =========================
        System.out.println("\n=== BOOKS BY CATEGORY ===");
        for (Book b : bookRepository.listBooksByCategory("Informatique")) {
            System.out.println(b);
        }

        // =========================
        // 14. LIST CATEGORIES
        // =========================
        System.out.println("\n=== ALL CATEGORIES ===");
        for (Category c : categoryRepository.getAll()) {
            System.out.println(c);
        }

        // =========================
        // 15. SEARCH CATEGORY
        // =========================
        System.out.println("\n=== SEARCH CATEGORY 'info' ===");
        for (Category c : categoryRepository.search("info")) {
            System.out.println(c);
        }

        // =========================
        // 16. COUNT CATEGORIES
        // =========================
        System.out.println("\n=== COUNT CATEGORIES ===");
        System.out.println(categoryRepository.countCategories());
    }
}