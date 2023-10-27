package com.detornium.binss.expressions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StringUtilsTest {

    @Test
    public void testUnqote() {
        String input = "\"test\"";
        String expected = "test";
        String result = StringUtils.unquote(input);
        assertEquals(expected, result);
    }

    @Test
    public void testIncorrectDoubleQuote() {
        String input = "\"test";
        assertThrows(IllegalArgumentException.class, () -> StringUtils.unquote(input));
    }

    @Test
    public void testIncorrectSingleQuote() {
        String input = "'test";
        assertThrows(IllegalArgumentException.class, () -> StringUtils.unquote(input));
    }

    @Test
    public void testQuotesMismatch() {
        String input = "'test\"";
        assertThrows(IllegalArgumentException.class, () -> StringUtils.unquote(input));
    }

    @Test
    public void testUnescapeString() {
        String input = "te\\'st";
        String expected = "te'st";
        String result = StringUtils.unescapeString(input);
        assertEquals(expected, result);
    }

    @Test
    public void testUnescapeUnicode() {
        String input = "te\\u0061st";
        String expected = "te\u0061st";
        String result = StringUtils.unescapeString(input);
        assertEquals(expected, result);
    }

    @Test
    public void testIncorrectUnicode() {
        String input = "te\\u006";
        assertThrows(IllegalArgumentException.class, () -> StringUtils.unescapeString(input));
    }

    @Test
    public void testIncorrectEscapeSequence() {
        String input = "te\\k";
        assertThrows(IllegalArgumentException.class, () -> StringUtils.unescapeString(input));
    }

    @Test
    public void testEndsWithEscapeCharacter() {
        String input = "te\\";
        assertThrows(IllegalArgumentException.class, () -> StringUtils.unescapeString(input));
    }

    @Test
    public void testAllEscapeSequences() {
        String input = "\\n\\t\\b\\r\\f\\\\\\'\\\"\\u0061";
        String expected = "\n\t\b\r\f\\\'\"\u0061";
        String result = StringUtils.unescapeString(input);
        assertEquals(expected, result);
    }
}
