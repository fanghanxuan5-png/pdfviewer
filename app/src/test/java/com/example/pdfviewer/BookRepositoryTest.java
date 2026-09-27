package com.example.pdfviewer;

import com.example.pdfviewer.model.Book;
import com.example.pdfviewer.repository.BookRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BookRepositoryTest {

    @Test
    public void testAddAndRetrieveBook() {
        BookRepository repo = new BookRepository();
        Book book = new Book(
                "book_1",
                "凡人修仙传",
                "content://media/external/file/101",
                1024 * 1024 * 5
        );

        repo.addOrUpdateBook(book);
        Book retrieved = repo.getBook("book_1");

        assertNotNull(retrieved);
        assertEquals("凡人修仙传", retrieved.getTitle());
        assertEquals(1, repo.getBooks().size());
    }

    @Test
    public void testUpdateProgress() {
        BookRepository repo = new BookRepository();
        Book book = new Book(
                "book_2",
                "斗破苍穹",
                "content://media/external/file/102",
                2048,
                System.currentTimeMillis(),
                0,
                0,
                100,
                0.0f
        );
        repo.addOrUpdateBook(book);

        repo.updateProgress(
                "book_2",
                50,
                10,
                101
        );

        Book updated = repo.getBook("book_2");
        assertNotNull(updated);
        assertEquals(50, updated.getCurrentParagraphIndex());
        assertEquals(10, updated.getCurrentScrollOffset());
        assertEquals(101, updated.getTotalParagraphs());
        assertEquals(0.5f, updated.getProgressPercent(), 0.001f);
        assertEquals("50%", updated.getFormattedProgress());
    }

    @Test
    public void testDeleteBook() {
        BookRepository repo = new BookRepository();
        Book book = new Book(
                "book_3",
                "大奉打更人",
                "content://media/external/file/103",
                512
        );
        repo.addOrUpdateBook(book);
        assertEquals(1, repo.getBooks().size());

        repo.deleteBook("book_3");
        assertNull(repo.getBook("book_3"));
        assertEquals(0, repo.getBooks().size());
    }
}
