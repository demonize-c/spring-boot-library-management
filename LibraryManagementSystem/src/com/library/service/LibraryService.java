package com.library.service;

import java.time.LocalDate;
import java.util.List;

import com.library.dao.BookDAO;
import com.library.dao.BookDAOImpl;
import com.library.dao.MemberDAO;
import com.library.dao.MemberDAOImpl;
import com.library.dao.TransactionDAO;
import com.library.dao.TransactionDAOImpl;
import com.library.exception.BookNotAvailableException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Transaction;

// This is the "business logic" layer. Main talks to this class,
// this class talks to the DAOs. Main never touches SQL directly.
public class LibraryService {

    private final BookDAO bookDAO = new BookDAOImpl();
    private final MemberDAO memberDAO = new MemberDAOImpl();
    private final TransactionDAO transactionDAO = new TransactionDAOImpl();

    private static final int LOAN_DAYS = 14;

    public void addBook(String title, String author, String isbn) {
        bookDAO.addBook(new Book(title, author, isbn));
    }

    public List<Book> getAllBooks() {
        return bookDAO.getAllBooks();
    }

    public List<Book> searchBooks(String title) {
        return bookDAO.searchByTitle(title);
    }

    public void registerMember(String name, String email, String phone) {
        memberDAO.addMember(new Member(name, email, phone));
    }

    public List<Member> getAllMembers() {
        return memberDAO.getAllMembers();
    }

    public void issueBook(int bookId, int memberId) throws BookNotAvailableException, MemberNotFoundException {
        Book book = bookDAO.getBookById(bookId);
        if (book == null || !book.isAvailable()) {
            throw new BookNotAvailableException("Book with ID " + bookId + " is not available.");
        }
        Member member = memberDAO.getMemberById(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member with ID " + memberId + " not found.");
        }

        LocalDate today = LocalDate.now();
        Transaction transaction = new Transaction(bookId, memberId, today, today.plusDays(LOAN_DAYS));
        transactionDAO.addTransaction(transaction);
        bookDAO.updateAvailability(bookId, false);
    }

    public void returnBook(int bookId) throws BookNotAvailableException {
        Transaction transaction = transactionDAO.getActiveTransactionForBook(bookId);
        if (transaction == null) {
            throw new BookNotAvailableException("No active loan found for book ID " + bookId);
        }
        transactionDAO.markReturned(transaction.getTransactionId(), LocalDate.now());
        bookDAO.updateAvailability(bookId, true);
    }

    public List<Transaction> getMemberHistory(int memberId) {
        return transactionDAO.getTransactionsByMember(memberId);
    }
}
