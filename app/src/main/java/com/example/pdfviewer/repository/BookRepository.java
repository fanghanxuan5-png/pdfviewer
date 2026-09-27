package com.example.pdfviewer.repository;

import com.example.pdfviewer.core.TxtReaderEngine;
import com.example.pdfviewer.model.Book;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BookRepository {

    private final TxtReaderEngine readerEngine;
    private final List<Book> books = new ArrayList<>();
    private final Object lock = new Object();

    public BookRepository(TxtReaderEngine readerEngine) {
        this.readerEngine = readerEngine != null ? readerEngine : new TxtReaderEngine();
    }

    public BookRepository() {
        this(new TxtReaderEngine());
    }

    public List<Book> getBooks() {
        synchronized (lock) {
            return Collections.unmodifiableList(new ArrayList<>(books));
        }
    }

    public Book getBook(String id) {
        if (id == null) return null;
        synchronized (lock) {
            for (Book b : books) {
                if (id.equals(b.getId())) {
                    return b;
                }
            }
            return null;
        }
    }

    public void addOrUpdateBook(Book book) {
        if (book == null) return;
        synchronized (lock) {
            int index = -1;
            for (int i = 0; i < books.size(); i++) {
                if (books.get(i).getId().equals(book.getId())) {
                    index = i;
                    break;
                }
            }
            if (index >= 0) {
                books.set(index, book);
            } else {
                books.add(0, book);
            }
        }
    }

    public void updateProgress(String id, int paragraphIndex, int scrollOffset, int totalParagraphs) {
        if (id == null) return;
        synchronized (lock) {
            for (int i = 0; i < books.size(); i++) {
                Book old = books.get(i);
                if (id.equals(old.getId())) {
                    int actualTotal = totalParagraphs > 0 ? totalParagraphs : old.getTotalParagraphs();
                    float progress = readerEngine.calculateProgress(paragraphIndex, actualTotal);
                    Book updated = old.copyWithProgress(paragraphIndex, scrollOffset, actualTotal, progress);
                    books.set(i, updated);
                    break;
                }
            }
        }
    }

    public void deleteBook(String id) {
        if (id == null) return;
        synchronized (lock) {
            books.removeIf(b -> id.equals(b.getId()));
        }
    }

    public void clear() {
        synchronized (lock) {
            books.clear();
        }
    }
}
