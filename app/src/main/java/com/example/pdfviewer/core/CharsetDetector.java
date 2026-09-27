package com.example.pdfviewer.core;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Utility to accurately detect character encoding for TXT files.
 * Supports UTF-8 (with or without BOM), UTF-16LE, UTF-16BE, and GBK/GB2312/GB18030.
 */
public final class CharsetDetector {

    public static final Charset GBK;

    static {
        Charset detectedGbk;
        try {
            detectedGbk = Charset.forName("GB18030");
        } catch (Exception e1) {
            try {
                detectedGbk = Charset.forName("GBK");
            } catch (Exception e2) {
                detectedGbk = StandardCharsets.UTF_8;
            }
        }
        GBK = detectedGbk;
    }

    private CharsetDetector() {}

    /**
     * Detect charset from raw byte array sample.
     */
    public static Charset detectCharset(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return StandardCharsets.UTF_8;
        }

        // 1. Check BOM
        if (bytes.length >= 3 &&
                (bytes[0] & 0xFF) == 0xEF &&
                (bytes[1] & 0xFF) == 0xBB &&
                (bytes[2] & 0xFF) == 0xBF) {
            return StandardCharsets.UTF_8;
        }
        if (bytes.length >= 2) {
            if ((bytes[0] & 0xFF) == 0xFE && (bytes[1] & 0xFF) == 0xFF) {
                return StandardCharsets.UTF_16BE;
            }
            if ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xFE) {
                return StandardCharsets.UTF_16LE;
            }
        }

        // 2. Validate UTF-8 compliance
        if (isValidUtf8(bytes)) {
            return StandardCharsets.UTF_8;
        }

        // 3. Fallback to GBK/GB18030 for Chinese txt novels
        return GBK;
    }

    /**
     * Detect charset from input stream by peeking at first 8KB.
     */
    public static Charset detectCharset(InputStream inputStream) throws IOException {
        byte[] buffer = new byte[8192];
        int read = inputStream.read(buffer);
        if (read <= 0) return StandardCharsets.UTF_8;
        byte[] sample = new byte[read];
        System.arraycopy(buffer, 0, sample, 0, read);
        return detectCharset(sample);
    }

    /**
     * Strict check whether the byte sequence strictly adheres to UTF-8 encoding rules.
     */
    public static boolean isValidUtf8(byte[] bytes) {
        int i = 0;
        int len = bytes.length;
        int nonAsciiCount = 0;

        while (i < len) {
            int b = bytes[i] & 0xFF;
            if (b <= 0x7F) {
                // 1-byte ASCII
                i++;
            } else if (b >= 0xC2 && b <= 0xDF) {
                // 2-byte sequence
                if (i + 1 >= len) return nonAsciiCount > 0;
                int b2 = bytes[i + 1] & 0xFF;
                if (b2 < 0x80 || b2 > 0xBF) return false;
                nonAsciiCount++;
                i += 2;
            } else if (b >= 0xE0 && b <= 0xEF) {
                // 3-byte sequence (Common Chinese characters)
                if (i + 2 >= len) return nonAsciiCount > 0;
                int b2 = bytes[i + 1] & 0xFF;
                int b3 = bytes[i + 2] & 0xFF;
                if (b == 0xE0 && b2 < 0xA0) return false;
                if (b == 0xED && b2 > 0x9F) return false;
                if (b2 < 0x80 || b2 > 0xBF || b3 < 0x80 || b3 > 0xBF) return false;
                nonAsciiCount++;
                i += 3;
            } else if (b >= 0xF0 && b <= 0xF4) {
                // 4-byte sequence
                if (i + 3 >= len) return nonAsciiCount > 0;
                int b2 = bytes[i + 1] & 0xFF;
                int b3 = bytes[i + 2] & 0xFF;
                int b4 = bytes[i + 3] & 0xFF;
                if (b == 0xF0 && b2 < 0x90) return false;
                if (b == 0xF4 && b2 > 0x8F) return false;
                if (b2 < 0x80 || b2 > 0xBF || b3 < 0x80 || b3 > 0xBF || b4 < 0x80 || b4 > 0xBF) return false;
                nonAsciiCount++;
                i += 4;
            } else {
                return false;
            }
        }
        return true;
    }
}
