package service;

import entity.Book;
import jakarta.persistence.EntityManager;
import repository.BookRepository;
import util.TransactionManager;

public class BookServiceProxy extends BookService {
    public BookServiceProxy(EntityManager entityManager, BookRepository bookRepository, TransactionManager transactionManager) {
        super(entityManager, bookRepository, transactionManager);
    }
    @Override
    public void addBook(Book book){
        transactionManager.execute(
                () -> {
                    super.addBook(book);
                    return book;
                }
        );
    }
}
