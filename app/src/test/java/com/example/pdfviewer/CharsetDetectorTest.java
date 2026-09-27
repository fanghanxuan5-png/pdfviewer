package com.example.pdfviewer;

import com.example.pdfviewer.core.CharsetDetector;
import org.junit.jupiter.api.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

public class CharsetDetectorTest {

    @Test
    public void testDetectUtf8WithBom() {
        byte[] bomBytes = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF, (byte) 'A'};
        Charset detected = CharsetDetector.detectCharset(bomBytes);
        assertEquals(StandardCharsets.UTF_8, detected);
    }

    @Test
    public void testDetectUtf16Le() {
        byte[] leBytes = new byte[]{(byte) 0xFF, (byte) 0xFE, (byte) 'A', 0x00};
        Charset detected = CharsetDetector.detectCharset(leBytes);
        assertEquals(StandardCharsets.UTF_16LE, detected);
    }

    @Test
    public void testDetectUtf16Be() {
        byte[] beBytes = new byte[]{(byte) 0xFE, (byte) 0xFF, 0x00, (byte) 'A'};
        Charset detected = CharsetDetector.detectCharset(beBytes);
        assertEquals(StandardCharsets.UTF_16BE, detected);
    }

    @Test
    public void testDetectUtf8PlainChinese() {
        String sample = "这是一段用于测试编码识别的中文文本。包含常用汉字。";
        byte[] utf8Bytes = sample.getBytes(StandardCharsets.UTF_8);
        Charset detected = CharsetDetector.detectCharset(utf8Bytes);
        assertEquals(StandardCharsets.UTF_8, detected);
        assertTrue(CharsetDetector.isValidUtf8(utf8Bytes));
    }

    @Test
    public void testDetectGbkChinese() {
        Charset gbkCharset = Charset.forName("GBK");
        String sample = "第一章 穿越异界，天地玄黄，宇宙洪荒。";
        byte[] gbkBytes = sample.getBytes(gbkCharset);

        Charset detected = CharsetDetector.detectCharset(gbkBytes);
        assertEquals(CharsetDetector.GBK, detected);
    }

    @Test
    public void testEmptyBytesFallbackToUtf8() {
        Charset detected = CharsetDetector.detectCharset(new byte[0]);
        assertEquals(StandardCharsets.UTF_8, detected);
    }
}
