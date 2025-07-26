/*
 * Copyright 2025 Taras Semaniv
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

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
