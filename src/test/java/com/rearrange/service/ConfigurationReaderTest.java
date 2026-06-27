package com.rearrange.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationReaderTest {

    private ConfigurationReader reader;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        reader = new ConfigurationReader();
    }

    private File createConfigFile(String content) throws Exception {
        File file = tempDir.resolve("Configuration.xml").toFile();
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
        }
        return file;
    }

    @Test
    @DisplayName("should read standard configuration")
    void testStandardConfig() throws Exception {
        File configFile = createConfigFile(
                "<Configuration><Thread>10</Thread><Mode>1</Mode></Configuration>"
        );

        reader.read(configFile);

        assertEquals(10, reader.getThreadCount());
        assertEquals(1, reader.getMode());
    }

    @Test
    @DisplayName("should read mode 2")
    void testMode2() throws Exception {
        File configFile = createConfigFile(
                "<Configuration><Thread>4</Thread><Mode>2</Mode></Configuration>"
        );

        reader.read(configFile);

        assertEquals(4, reader.getThreadCount());
        assertEquals(2, reader.getMode());
    }

    @Test
    @DisplayName("should clamp thread count to 1 when below minimum")
    void testThreadBelowMinimum() throws Exception {
        File configFile = createConfigFile(
                "<Configuration><Thread>0</Thread><Mode>1</Mode></Configuration>"
        );

        reader.read(configFile);

        assertEquals(1, reader.getThreadCount());
    }

    @Test
    @DisplayName("should clamp thread count to 1 for negative value")
    void testNegativeThread() throws Exception {
        File configFile = createConfigFile(
                "<Configuration><Thread>-5</Thread><Mode>1</Mode></Configuration>"
        );

        reader.read(configFile);

        assertEquals(1, reader.getThreadCount());
    }

    @Test
    @DisplayName("should clamp thread count to 10 when above maximum")
    void testThreadAboveMaximum() throws Exception {
        File configFile = createConfigFile(
                "<Configuration><Thread>100</Thread><Mode>1</Mode></Configuration>"
        );

        reader.read(configFile);

        assertEquals(10, reader.getThreadCount());
    }

    @Test
    @DisplayName("should default to mode 1 for invalid mode")
    void testInvalidMode() throws Exception {
        File configFile = createConfigFile(
                "<Configuration><Thread>5</Thread><Mode>3</Mode></Configuration>"
        );

        reader.read(configFile);

        assertEquals(1, reader.getMode());
    }

    @Test
    @DisplayName("should default to mode 1 for mode 0")
    void testModeZero() throws Exception {
        File configFile = createConfigFile(
                "<Configuration><Thread>5</Thread><Mode>0</Mode></Configuration>"
        );

        reader.read(configFile);

        assertEquals(1, reader.getMode());
    }

    @Test
    @DisplayName("should handle configuration with whitespace and comments")
    void testConfigWithWhitespace() throws Exception {
        File configFile = createConfigFile(
                "<Configuration>\n" +
                "    <Thread> 8 </Thread>\n" +
                "    <!-- comment -->\n" +
                "    <Mode> 2 </Mode>\n" +
                "</Configuration>"
        );

        reader.read(configFile);

        assertEquals(8, reader.getThreadCount());
        assertEquals(2, reader.getMode());
    }

    @Test
    @DisplayName("should throw for non-numeric thread value")
    void testNonNumericThread() throws Exception {
        File configFile = createConfigFile(
                "<Configuration><Thread>abc</Thread><Mode>1</Mode></Configuration>"
        );

        assertThrows(NumberFormatException.class, () -> reader.read(configFile));
    }

    @Test
    @DisplayName("should throw for malformed XML")
    void testMalformedXml() throws Exception {
        File configFile = createConfigFile("not xml at all");

        assertThrows(Exception.class, () -> reader.read(configFile));
    }

    @Test
    @DisplayName("should have default values before reading")
    void testDefaultValues() {
        assertEquals(1, reader.getThreadCount());
        assertEquals(1, reader.getMode());
    }

    @Test
    @DisplayName("should accept thread count of 1")
    void testThreadCountOne() throws Exception {
        File configFile = createConfigFile(
                "<Configuration><Thread>1</Thread><Mode>1</Mode></Configuration>"
        );

        reader.read(configFile);

        assertEquals(1, reader.getThreadCount());
    }

    @Test
    @DisplayName("should accept thread count of 10")
    void testThreadCountTen() throws Exception {
        File configFile = createConfigFile(
                "<Configuration><Thread>10</Thread><Mode>1</Mode></Configuration>"
        );

        reader.read(configFile);

        assertEquals(10, reader.getThreadCount());
    }
}
