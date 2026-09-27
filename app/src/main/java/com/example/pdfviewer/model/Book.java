package com.example.pdfviewer.model;

import java.util.Locale;
import java.util.Objects;

public class Book {
    private final String id;
    private final String title;
    private final String uriString;
    private final long sizeBytes;
    private final long lastReadTimestamp;
    private final int currentParagraphIndex;
    private final int currentScrollOffset;
    private final int totalParagraphs;
    private final float progressPercent;

    public Book(String id, String title, String uriString, long sizeBytes,
                long lastReadTimestamp, int currentParagraphIndex,
                int currentScrollOffset, int totalParagraphs, float progressPercent) {
        this.id = id;
        this.title = title;
        this.uriString = uriString;
        this.sizeBytes = sizeBytes;
        this.lastReadTimestamp = lastReadTimestamp;
        this.currentParagraphIndex = currentParagraphIndex;
        this.currentScrollOffset = currentScrollOffset;
        this.totalParagraphs = totalParagraphs;
        this.progressPercent = progressPercent;
    }

    public Book(String id, String title, String uriString, long sizeBytes) {
        this(id, title, uriString, sizeBytes, System.currentTimeMillis(), 0, 0, 0, 0.0f);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getUriString() {
        return uriString;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public long getLastReadTimestamp() {
        return lastReadTimestamp;
    }

    public int getCurrentParagraphIndex() {
        return currentParagraphIndex;
    }

    public int getCurrentScrollOffset() {
        return currentScrollOffset;
    }

    public int getTotalParagraphs() {
        return totalParagraphs;
    }

    public float getProgressPercent() {
        return progressPercent;
    }

    public String getFormattedProgress() {
        return (int) (progressPercent * 100) + "%";
    }

    public String getFormattedSize() {
        if (sizeBytes >= 1024 * 1024) {
            return String.format(Locale.US, "%.2f MB", sizeBytes / (1024.0 * 1024.0));
        } else if (sizeBytes >= 1024) {
            return String.format(Locale.US, "%.1f KB", sizeBytes / 1024.0);
        } else {
            return sizeBytes + " B";
        }
    }

    public Book copyWithProgress(int paragraphIndex, int scrollOffset, int totalParagraphs, float progressPercent) {
        return new Book(
                this.id,
                this.title,
                this.uriString,
                this.sizeBytes,
                System.currentTimeMillis(),
                paragraphIndex,
                scrollOffset,
                totalParagraphs,
                progressPercent
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return sizeBytes == book.sizeBytes &&
                currentParagraphIndex == book.currentParagraphIndex &&
                currentScrollOffset == book.currentScrollOffset &&
                totalParagraphs == book.totalParagraphs &&
                Float.compare(book.progressPercent, progressPercent) == 0 &&
                Objects.equals(id, book.id) &&
                Objects.equals(title, book.title) &&
                Objects.equals(uriString, book.uriString);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, uriString, sizeBytes, currentParagraphIndex, currentScrollOffset, totalParagraphs, progressPercent);
    }
}
