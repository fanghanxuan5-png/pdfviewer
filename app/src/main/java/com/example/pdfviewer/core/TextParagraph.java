package com.example.pdfviewer.core;

import java.util.Objects;

public final class TextParagraph {
    private final int index;
    private final String text;
    private final int charCount;

    public TextParagraph(int index, String text, int charCount) {
        this.index = index;
        this.text = text;
        this.charCount = charCount;
    }

    public int getIndex() {
        return index;
    }

    public String getText() {
        return text;
    }

    public int getCharCount() {
        return charCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TextParagraph that = (TextParagraph) o;
        return index == that.index && charCount == that.charCount && Objects.equals(text, that.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(index, text, charCount);
    }

    @Override
    public String toString() {
        return "TextParagraph{" +
                "index=" + index +
                ", text='" + text + '\'' +
                ", charCount=" + charCount +
                '}';
    }
}
