/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.doxia;

import javax.inject.Inject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.maven.doxia.DefaultConverter.DoxiaFormat;
import org.apache.maven.doxia.wrapper.InputFileWrapper;
import org.apache.maven.doxia.wrapper.InputReaderWrapper;
import org.apache.maven.doxia.wrapper.OutputFileWrapper;
import org.apache.maven.doxia.wrapper.OutputStreamWrapper;
import org.codehaus.plexus.util.FileUtils;
import org.codehaus.plexus.util.IOUtil;
import org.eclipse.sisu.launch.InjectedTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertLinesMatch;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Tests Doxia converter.
 *
 * @author <a href="mailto:vincent.siveton@gmail.com">Vincent Siveton</a>
 */
class ConverterTest extends InjectedTest {
    @Inject
    private Converter converter;

    private boolean formatOutput;

    /** {@inheritDoc} */
    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();
        formatOutput = Boolean.parseBoolean(System.getProperty("format", "false"));
    }

    /** {@inheritDoc} */
    @AfterEach
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
        converter = null;
    }

    /**
     * Input file / output dir
     *
     * @see Converter#convert(InputFileWrapper, OutputFileWrapper)
     * @throws Exception if any
     */
    @Test
    void fileConverterWithInputFileOutputDir() throws Exception {
        String in = getBasedir() + "/src/test/resources/unit/Doxia.htm";
        String out = getBasedir() + "/target/unit/";

        InputFileWrapper input = InputFileWrapper.valueOf(in, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());
        OutputFileWrapper output = OutputFileWrapper.valueOf(out, DoxiaFormat.APT, StandardCharsets.UTF_8.name());

        converter.setFormatOutput(formatOutput);
        converter.convert(input, output);
        assertTrue(Files.exists(Paths.get(out, "Doxia.apt")));
        assertTrue(Files.size(Paths.get(out, "Doxia.apt")) != 0);

        FileUtils.deleteDirectory(new File(getBasedir() + "/target/unit/"));
    }

    /**
     * Input file / output dir
     *
     * @see Converter#convert(InputFileWrapper, OutputFileWrapper)
     * @throws Exception if any
     */
    @Test
    void fileConverterWithInputDirOutputDir() throws Exception {
        String in = getBasedir() + "/src/test/resources/unit/apt";
        String out = getBasedir() + "/target/unit/";

        InputFileWrapper input = InputFileWrapper.valueOf(in, DoxiaFormat.APT, StandardCharsets.UTF_8.name());
        OutputFileWrapper output = OutputFileWrapper.valueOf(out, DoxiaFormat.MARKDOWN, StandardCharsets.UTF_8.name());

        converter.setFormatOutput(formatOutput);
        converter.convert(input, output);
        assertTrue(Files.exists(Paths.get(out, "test.md")));
        assertTrue(Files.size(Paths.get(out, "test.md")) != 0);
        assertTrue(Files.exists(Paths.get(out, "child/test.md")));
        assertTrue(Files.size(Paths.get(out, "child/test.md")) != 0);

        FileUtils.deleteDirectory(new File(getBasedir() + "/target/unit/"));
    }

    /**
     * Input file / output file
     *
     * @see Converter#convert(InputFileWrapper, OutputFileWrapper)
     * @throws Exception if any
     */
    @Test
    void fileConverterWithInputFileOutputFile() throws Exception {
        String in = getBasedir() + "/src/test/resources/unit/Doxia.htm";
        String out = getBasedir() + "/target/unit/Doxia.apt";

        InputFileWrapper input = InputFileWrapper.valueOf(in, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());
        OutputFileWrapper output = OutputFileWrapper.valueOf(out, DoxiaFormat.APT, StandardCharsets.UTF_8.name());

        converter.setFormatOutput(formatOutput);
        converter.convert(input, output);
        assertTrue(Files.exists(Paths.get(out)));
        assertTrue(Files.size(Paths.get(out)) != 0);

        FileUtils.deleteDirectory(new File(getBasedir() + "/target/unit/"));
    }

    /**
     * Input apt file / output file
     *
     * @see Converter#convert(InputFileWrapper, OutputFileWrapper)
     * @throws Exception if any
     */
    @Test
    void aptFileConverter() throws Exception {
        String in = getBasedir() + "/src/test/resources/unit/apt/test.apt";
        String out = getBasedir() + "/target/unit/file/apt/test.apt.xhtml";

        InputFileWrapper input = InputFileWrapper.valueOf(in, DoxiaFormat.APT, StandardCharsets.UTF_8.name());
        OutputFileWrapper output = OutputFileWrapper.valueOf(out, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());

        converter.setFormatOutput(formatOutput);
        converter.convert(input, output);
        assertTrue(Files.exists(Paths.get(out)));
        assertTrue(Files.size(Paths.get(out)) != 0);

        in = getBasedir() + "/target/unit/file/apt/test.apt.xhtml";
        out = getBasedir() + "/target/unit/file/apt/test.apt";

        input = InputFileWrapper.valueOf(in, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());
        output = OutputFileWrapper.valueOf(out, DoxiaFormat.APT, StandardCharsets.UTF_8.name());

        converter.setFormatOutput(formatOutput);
        converter.convert(input, output);
        assertTrue(Files.exists(Paths.get(out)));
        assertTrue(Files.size(Paths.get(out)) != 0);
    }

    /**
     * Input fml dir / output dir
     *
     * @see Converter#convert(InputFileWrapper, OutputFileWrapper)
     * @throws Exception if any
     */
    @Test
    void fmlFileConverter() throws Exception {
        String in = getBasedir() + "/src/test/resources/unit/fml/test.fml";
        String out = getBasedir() + "/target/unit/file/fml/test.fml.xhtml";

        InputFileWrapper input = InputFileWrapper.valueOf(in, DoxiaFormat.FML, StandardCharsets.UTF_8.name());
        OutputFileWrapper output = OutputFileWrapper.valueOf(out, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());

        converter.setFormatOutput(formatOutput);
        converter.convert(input, output);
        assertTrue(Files.exists(Paths.get(out)));
        assertTrue(Files.size(Paths.get(out)) != 0);

        // opposite conversion not supported
    }

    /**
     * Input xdoc file / output dir
     *
     * @see Converter#convert(InputFileWrapper, OutputFileWrapper)
     * @throws Exception if any
     */
    @Test
    void xdocFileConverter() throws Exception {
        String in = getBasedir() + "/src/test/resources/unit/xdoc/test.xml";
        String out = getBasedir() + "/target/unit/file/xdoc/test.xdoc.xhtml";

        InputFileWrapper input = InputFileWrapper.valueOf(in, DoxiaFormat.XDOC, StandardCharsets.UTF_8.name());
        OutputFileWrapper output = OutputFileWrapper.valueOf(out, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());

        converter.setFormatOutput(formatOutput);
        converter.convert(input, output);
        assertTrue(Files.exists(Paths.get(out)));
        assertTrue(Files.size(Paths.get(out)) != 0);

        in = getBasedir() + "/target/unit/file/xdoc/test.xdoc.xhtml";
        out = getBasedir() + "/target/unit/file/xdoc/test.xdoc";

        input = InputFileWrapper.valueOf(in, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());
        output = OutputFileWrapper.valueOf(out, DoxiaFormat.XDOC, StandardCharsets.UTF_8.name());

        converter.setFormatOutput(formatOutput);
        converter.convert(input, output);
        assertTrue(Files.exists(Paths.get(out)));
        assertTrue(Files.size(Paths.get(out)) != 0);
    }

    /**
     * Input xhtml file / output dir
     *
     * @see Converter#convert(InputFileWrapper, OutputFileWrapper)
     * @throws Exception if any
     */
    @Test
    void xhtmlFileConverter() throws Exception {
        String in = getBasedir() + "/src/test/resources/unit/xhtml/test.xhtml";
        String out = getBasedir() + "/target/unit/file/xhtml/test.xhtml.xhtml";

        InputFileWrapper input = InputFileWrapper.valueOf(in, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());
        OutputFileWrapper output = OutputFileWrapper.valueOf(out, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());

        converter.setFormatOutput(formatOutput);
        converter.convert(input, output);
        assertTrue(Files.exists(Paths.get(out)));
        assertTrue(Files.size(Paths.get(out)) != 0);

        in = getBasedir() + "/target/unit/file/xhtml/test.xhtml.xhtml";
        out = getBasedir() + "/target/unit/file/xhtml/test.xhtml";

        input = InputFileWrapper.valueOf(in, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());
        output = OutputFileWrapper.valueOf(out, DoxiaFormat.XHTML, StandardCharsets.UTF_8.name());

        converter.setFormatOutput(formatOutput);
        converter.convert(input, output);
        assertTrue(Files.exists(Paths.get(out)));
        assertTrue(Files.size(Paths.get(out)) != 0);
    }

    /**
     * Input apt reader / output writer
     *
     * @see Converter#convert(InputReaderWrapper, OutputStreamWrapper)
     * @throws Exception if any
     */
    @Test
    void aptWriterConverter() throws Exception {
        String in = getBasedir() + "/src/test/resources/unit/apt/test.apt";
        String out = getBasedir() + "/target/unit/writer/apt/test.apt.xhtml";

        Path inFile = Paths.get(in);
        Path outFile = Paths.get(out);
        Files.createDirectories(outFile.getParent());

        try (OutputStream fo = Files.newOutputStream(outFile)) {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            InputReaderWrapper input = InputReaderWrapper.valueOf(
                    new InputStreamReader(Files.newInputStream(inFile), Charset.defaultCharset()), DoxiaFormat.APT);
            OutputStreamWrapper output = OutputStreamWrapper.valueOf(outputStream, DoxiaFormat.XHTML, "UTF-8");

            converter.setFormatOutput(formatOutput);
            converter.convert(input, output);

            IOUtil.copy(outputStream.toByteArray(), fo);
        }

        assertTrue(Files.exists(outFile));
        assertTrue(Files.size(outFile) != 0);
    }

    /**
     * Input xdoc (autodetect) reader / output writer
     *
     * @see Converter#convert(InputReaderWrapper, OutputStreamWrapper)
     * @throws Exception if any
     */
    @Test
    void autoDetectConverter() throws Exception {
        String in = getBasedir() + "/src/test/resources/unit/xdoc/test.xml";
        String out = getBasedir() + "/target/unit/writer/apt/test.xdoc.apt";

        File inFile = new File(in);
        File outFile = new File(out);
        outFile.getParentFile().mkdirs();

        try (Writer fw = new OutputStreamWriter(Files.newOutputStream(outFile.toPath()), Charset.defaultCharset())) {
            StringWriter writer = new StringWriter();

            InputFileWrapper input =
                    InputFileWrapper.valueOf(inFile.getAbsolutePath(), DoxiaFormat.autoDetectFormat(inFile));
            OutputFileWrapper output = OutputFileWrapper.valueOf(outFile.getAbsolutePath(), DoxiaFormat.XHTML);

            converter.setFormatOutput(formatOutput);
            converter.convert(input, output);

            IOUtil.copy(writer.toString(), fw);

            assertTrue(outFile.exists());
            assertTrue(outFile.length() != 0);
        }

        in = getBasedir() + "/src/test/resources/unit/apt/test.apt";
        out = getBasedir() + "/target/unit/writer/apt/test.apt.xhtml";

        inFile = new File(in);
        outFile = new File(out);
        outFile.getParentFile().mkdirs();

        try (Writer fw = new OutputStreamWriter(Files.newOutputStream(outFile.toPath()), Charset.defaultCharset())) {
            StringWriter writer = new StringWriter();

            InputFileWrapper input =
                    InputFileWrapper.valueOf(inFile.getAbsolutePath(), DoxiaFormat.autoDetectFormat(inFile));
            OutputFileWrapper output = OutputFileWrapper.valueOf(outFile.getAbsolutePath(), DoxiaFormat.XHTML);

            converter.setFormatOutput(formatOutput);
            converter.convert(input, output);

            IOUtil.copy(writer.toString(), fw);

            assertTrue(outFile.exists());
            assertTrue(outFile.length() != 0);
        }

        in = getBasedir() + "/src/test/resources/unit/apt/test.unknown";
        out = getBasedir() + "/target/unit/writer/apt/test.apt.xhtml";

        inFile = new File(in);
        outFile = new File(out);
        outFile.getParentFile().mkdirs();

        try (Writer fw = new OutputStreamWriter(Files.newOutputStream(outFile.toPath()), Charset.defaultCharset())) {
            InputFileWrapper input =
                    InputFileWrapper.valueOf(inFile.getAbsolutePath(), DoxiaFormat.autoDetectFormat(inFile));
            OutputFileWrapper output = OutputFileWrapper.valueOf(outFile.getAbsolutePath(), DoxiaFormat.XHTML);

            converter.setFormatOutput(formatOutput);
            converter.convert(input, output);

            fail();
        } catch (UnsupportedOperationException e) {
            // expected
        }

        in = getBasedir() + "/src/test/resources/unit/xhtml/test.xhtml";
        out = getBasedir() + "/target/unit/writer/xhtml/test.html5.xhtml";

        inFile = new File(in);
        outFile = new File(out);
        outFile.getParentFile().mkdirs();

        try (Writer fw = new OutputStreamWriter(Files.newOutputStream(outFile.toPath()), Charset.defaultCharset())) {
            StringWriter writer = new StringWriter();

            InputFileWrapper input =
                    InputFileWrapper.valueOf(inFile.getAbsolutePath(), DoxiaFormat.autoDetectFormat(inFile));
            OutputFileWrapper output = OutputFileWrapper.valueOf(outFile.getAbsolutePath(), DoxiaFormat.XHTML);

            converter.setFormatOutput(formatOutput);
            converter.convert(input, output);

            IOUtil.copy(writer.toString(), fw);

            assertTrue(outFile.exists());
            assertTrue(outFile.length() != 0);
        }
    }

    private String autoDetectEncoding(File f) {
        return DefaultConverter.autoDetectEncoding(f);
    }

    private String autoDetectEncoding(String filename) {
        return autoDetectEncoding(new File(getBasedir() + "/src/test/resources/unit/" + filename));
    }

    /**
     * Test {@link DefaultConverter#autoDetectEncoding(File)}
     */
    @Test
    void autodetectEncoding() {
        assertEquals("ISO-8859-1", autoDetectEncoding("apt/test.apt"));
        assertEquals("UTF-8", autoDetectEncoding("fml/test.fml")); // plexus-utils should detect ISO-8859-1
        assertEquals("UTF-8", autoDetectEncoding("xhtml/test.xhtml"));
    }

    private DoxiaFormat autoDetectFormat(File f) {
        return DefaultConverter.DoxiaFormat.autoDetectFormat(f);
    }

    private DoxiaFormat autoDetectFormat(String filename) {
        return autoDetectFormat(new File(getBasedir() + "/src/test/resources/unit/" + filename));
    }

    /**
     * Test {@link DefaultConverter.DoxiaFormat#autoDetectFormat(File)}
     *
     */
    @Test
    void autodetectFormat() {
        assertEquals(DoxiaFormat.APT, autoDetectFormat("apt/test.apt"));

        try {
            autoDetectFormat("apt/test.unknown");
            fail();
        } catch (UnsupportedOperationException e) {
            // expected
        }

        assertEquals(DoxiaFormat.FML, autoDetectFormat("fml/test.fml"));
        assertEquals(DoxiaFormat.XHTML, autoDetectFormat("xhtml/test.xhtml"));
        assertEquals(DoxiaFormat.MARKDOWN, autoDetectFormat("markdown/test.md"));
        assertEquals(DoxiaFormat.MARKDOWN, autoDetectFormat("markdown/test.markdown"));
    }

    @Test
    void fileNamePatternsCoverEveryExtension() {
        assertEquals(
                "**/*.md,**/*.md.vm,**/*.markdown,**/*.markdown.vm",
                DefaultConverter.getFileNamePatterns(DoxiaFormat.MARKDOWN.getExtensions(), true));
        assertEquals("**/*.apt", DefaultConverter.getFileNamePatterns(DoxiaFormat.APT.getExtensions(), false));
    }

    @Test
    void testAptToMarkdownWithMacro() throws Exception {
        Path in = Paths.get(getBasedir() + "/src/test/resources/unit/apt/macro.apt");
        Path expectedOut = Paths.get(getBasedir() + "//src/test/resources/unit/markdown/macro.md");

        try (ByteArrayOutputStream output = new ByteArrayOutputStream();
                Reader reader = Files.newBufferedReader(in, StandardCharsets.UTF_8)) {
            converter.convert(
                    InputReaderWrapper.valueOf(reader, DoxiaFormat.APT),
                    OutputStreamWrapper.valueOf(output, DoxiaFormat.MARKDOWN, StandardCharsets.UTF_8.name()));

            try (BufferedReader outputReader =
                    new BufferedReader(new StringReader(new String(output.toByteArray(), StandardCharsets.UTF_8)))) {
                assertLinesMatch(Files.readAllLines(expectedOut).stream(), outputReader.lines());
            }
        }
    }

    @Test
    void xdocObjectSurvivesConversionToMarkdown() throws Exception {
        String xdoc = "<?xml version=\"1.0\"?>\n"
                + "<document><properties><title>T</title></properties><body>\n"
                + "<section name=\"S\">\n"
                + "<p><object type=\"image/svg+xml\" data=\"x.svg\"/></p>\n"
                + "<p>Text after the object.</p>\n"
                + "</section></body></document>\n";

        try (ByteArrayOutputStream output = new ByteArrayOutputStream();
                Reader reader = new StringReader(xdoc)) {
            converter.convert(
                    InputReaderWrapper.valueOf(reader, DoxiaFormat.XDOC),
                    OutputStreamWrapper.valueOf(output, DoxiaFormat.MARKDOWN, StandardCharsets.UTF_8.name()));

            String markdown = new String(output.toByteArray(), StandardCharsets.UTF_8);
            assertTrue(
                    markdown.contains("<object type=\"image/svg+xml\" data=\"x.svg\"></object>"),
                    "object element missing from:\n" + markdown);
            assertTrue(markdown.contains("Text after the object."), "text after object missing from:\n" + markdown);
        }
    }

    /**
     * Converts a shared source directory, such as <code>src/site/source</code>, in place: every document not yet in
     * Markdown is converted next to its source, picking the parser by its extension.
     */
    @Test
    void sharedSourceDirectoryInPlace(@TempDir Path tempDir) throws Exception {
        Path dir = tempDir.resolve("source");
        String markdown = "# Index\n\nAlready Markdown.\n";
        write(dir.resolve("index.md"), markdown);
        write(dir.resolve("guide/usage.apt"), "Usage\n\n* APT\n\n  Text.\n");
        write(
                dir.resolve("about.xml"),
                "<document><body><section name=\"About\"><p>XDoc</p></section></body></document>");
        write(
                dir.resolve("faq.fml"),
                "<faqs title=\"FAQ\"><part id=\"p\"><faq id=\"q\"><question>Q?</question>"
                        + "<answer><p>A.</p></answer></faq></part></faqs>");
        write(dir.resolve("notes.apt.vm"), "Notes\n\n* Version\n\n  ${project.version}\n");
        write(dir.resolve("site.xml"), "<site><body/></site>");

        converter.convert(
                InputFileWrapper.valueOf(dir.toString(), null),
                OutputFileWrapper.valueOf(dir.toString(), DoxiaFormat.MARKDOWN, StandardCharsets.UTF_8.name()));

        assertTrue(Files.isRegularFile(dir.resolve("guide/usage.md")));
        assertTrue(readFile(dir.resolve("about.md")).contains("XDoc"));
        assertTrue(readFile(dir.resolve("faq.md")).contains("Q?"));
        assertTrue(readFile(dir.resolve("notes.md.vm")).contains("${project.version}"));
        assertEquals(markdown, readFile(dir.resolve("index.md")));
        assertFalse(Files.exists(dir.resolve("site.md")));
    }

    @Test
    void sharedSourceDirectoryRejectsTwoSourcesForOneOutput(@TempDir Path tempDir) throws Exception {
        Path dir = tempDir.resolve("source");
        write(dir.resolve("usage.apt"), "Usage\n\n* APT\n\n  Text.\n");
        write(dir.resolve("usage.xml"), "<document><body><section name=\"Usage\"/></body></document>");

        ConverterException e = assertThrows(
                ConverterException.class,
                () -> converter.convert(
                        InputFileWrapper.valueOf(dir.toString(), null),
                        OutputFileWrapper.valueOf(
                                dir.toString(), DoxiaFormat.MARKDOWN, StandardCharsets.UTF_8.name())));
        assertTrue(e.getMessage().contains("usage.md"), e.getMessage());
        assertFalse(Files.exists(dir.resolve("usage.md")));
    }

    /**
     * A hand-written document in the output format must not be overwritten by the conversion of a source that maps
     * to the same file.
     */
    @Test
    void sharedSourceDirectoryKeepsExistingTargetFormatDocument(@TempDir Path tempDir) throws Exception {
        Path dir = tempDir.resolve("source");
        String handWritten = "# Usage\n\nHand-written.\n";
        write(dir.resolve("usage.md"), handWritten);
        write(dir.resolve("usage.apt"), "Usage\n\n* APT\n\n  Text.\n");

        ConverterException e = assertThrows(
                ConverterException.class,
                () -> converter.convert(
                        InputFileWrapper.valueOf(dir.toString(), null),
                        OutputFileWrapper.valueOf(
                                dir.toString(), DoxiaFormat.MARKDOWN, StandardCharsets.UTF_8.name())));
        assertTrue(e.getMessage().contains("usage.md"), e.getMessage());
        assertEquals(handWritten, readFile(dir.resolve("usage.md")));
    }

    private static void write(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
    }

    private static String readFile(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }
}
