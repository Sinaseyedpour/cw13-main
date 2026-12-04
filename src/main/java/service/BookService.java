package service;

import entity.Book;
import entity.Loan;
import jakarta.persistence.EntityManager;
import repository.BookRepository;
import util.TransactionManager;

public class BookService {

    protected final EntityManager entityManager;
    protected final TransactionManager transactionManager;
    protected final BookRepository bookRepository;

    public BookService(EntityManager entityManager, BookRepository bookRepository,TransactionManager transactionManager) {

        this.entityManager = entityManager;
        this.transactionManager =transactionManager;
        this.bookRepository = bookRepository;
    }

    public void addBook(Book book) {
        Book fetchBook = bookRepository.findByIsbn(book.getIsbn());
        if (fetchBook != null) {
            throw new IllegalArgumentException("already exists");
        }
        bookRepository.save(book);

    }
}
