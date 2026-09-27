package com.example.pdfviewer.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TxtReaderEngine {

    /**
     * Parse text string into indexed paragraphs for smooth vertical scrolling.
     */
    public List<TextParagraph> parseTextToParagraphs(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return Collections.emptyList();
        }

        String[] lines = rawText.split("\r?\n");
        List<TextParagraph> paragraphs = new ArrayList<>();
        int paragraphIndex = 0;

        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                // Add comfortable 2-space Chinese full-width indent if not already present
                String formattedText;
                if (trimmed.startsWith("\u3000\u3000") || trimmed.startsWith("  ")) {
                    formattedText = trimmed;
                } else {
                    formattedText = "\u3000\u3000" + trimmed;
                }
                paragraphs.add(new TextParagraph(paragraphIndex++, formattedText, trimmed.length()));
            }
        }

        return paragraphs;
    }

    /**
     * Load paragraphs from an InputStream, auto-detecting encoding if not provided.
     */
    public List<TextParagraph> loadFromStream(InputStream inputStream, Charset preferredCharset) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[8192];
        int nRead;
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        byte[] bytes = buffer.toByteArray();

        Charset charset = (preferredCharset != null) ? preferredCharset : CharsetDetector.detectCharset(bytes);

        String content;
        // Strip BOM if present
        if (bytes.length >= 3 &&
                (bytes[0] & 0xFF) == 0xEF &&
                (bytes[1] & 0xFF) == 0xBB &&
                (bytes[2] & 0xFF) == 0xBF &&
                StandardCharsets.UTF_8.equals(charset)) {
            content = new String(bytes, 3, bytes.length - 3, charset);
        } else {
            content = new String(bytes, charset);
        }

        return parseTextToParagraphs(content);
    }

    public List<TextParagraph> loadFromStream(InputStream inputStream) throws IOException {
        return loadFromStream(inputStream, null);
    }

    /**
     * Calculate reading percentage [0.0f .. 1.0f]
     */
    public float calculateProgress(int currentIndex, int totalParagraphs) {
        if (totalParagraphs <= 1) {
            return (totalParagraphs == 1) ? 1.0f : 0.0f;
        }
        float progress = (float) currentIndex / (float) (totalParagraphs - 1);
        if (progress < 0.0f) return 0.0f;
        if (progress > 1.0f) return 1.0f;
        return progress;
    }

    /**
     * Calculate target paragraph index from percentage [0.0f .. 1.0f]
     */
    public int calculateIndexFromProgress(float progress, int totalParagraphs) {
        if (totalParagraphs <= 0) return 0;
        int target = Math.round(progress * (totalParagraphs - 1));
        if (target < 0) return 0;
        if (target >= totalParagraphs) return totalParagraphs - 1;
        return target;
    }
}
