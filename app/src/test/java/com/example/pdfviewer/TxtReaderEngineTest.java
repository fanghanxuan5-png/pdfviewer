package com.example.pdfviewer;

import com.example.pdfviewer.core.TextParagraph;
import com.example.pdfviewer.core.TxtReaderEngine;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TxtReaderEngineTest {

    private final TxtReaderEngine engine = new TxtReaderEngine();

    @Test
    public void testParseTextToParagraphsNormalizesAndIndents() {
        String raw = "第一章 初始\n\n天地玄黄，宇宙洪荒。\n日月盈昃，辰宿列张。\n\n";
        List<TextParagraph> paragraphs = engine.parseTextToParagraphs(raw);

        assertEquals(3, paragraphs.size());
        assertEquals(0, paragraphs.get(0).getIndex());
        assertTrue(paragraphs.get(0).getText().startsWith("\u3000\u3000第一章 初始"));
        assertEquals(1, paragraphs.get(1).getIndex());
        assertTrue(paragraphs.get(1).getText().startsWith("\u3000\u3000天地玄黄"));
        assertEquals(2, paragraphs.get(2).getIndex());
        assertTrue(paragraphs.get(2).getText().startsWith("\u3000\u3000日月盈昃"));
    }

    @Test
    public void testParseEmptyTextReturnsEmptyList() {
        List<TextParagraph> paragraphs = engine.parseTextToParagraphs("   \n\n  \n");
        assertTrue(paragraphs.isEmpty());
    }

    @Test
    public void testCalculateProgress() {
        assertEquals(0.0f, engine.calculateProgress(0, 10), 0.001f);
        assertEquals(0.5f, engine.calculateProgress(5, 11), 0.001f);
        assertEquals(1.0f, engine.calculateProgress(9, 10), 0.001f);
        assertEquals(1.0f, engine.calculateProgress(0, 1), 0.001f);
        assertEquals(0.0f, engine.calculateProgress(0, 0), 0.001f);
    }

    @Test
    public void testCalculateIndexFromProgress() {
        assertEquals(0, engine.calculateIndexFromProgress(0.0f, 100));
        assertEquals(50, engine.calculateIndexFromProgress(0.5f, 101));
        assertEquals(99, engine.calculateIndexFromProgress(1.0f, 100));
        assertEquals(0, engine.calculateIndexFromProgress(0.5f, 0));
    }

    @Test
    public void testLoadFromStreamWithBom() throws IOException {
        String sample = "测试内容";
        byte[] bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] textBytes = sample.getBytes(StandardCharsets.UTF_8);
        byte[] all = new byte[bom.length + textBytes.length];
        System.arraycopy(bom, 0, all, 0, bom.length);
        System.arraycopy(textBytes, 0, all, bom.length, textBytes.length);

        ByteArrayInputStream stream = new ByteArrayInputStream(all);
        List<TextParagraph> paragraphs = engine.loadFromStream(stream);
        assertEquals(1, paragraphs.size());
        assertTrue(paragraphs.get(0).getText().contains("测试内容"));
    }
}
