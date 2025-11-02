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

class StringUtils {
    public static String unquote(String value) {
        if (value.length() < 2 || (value.charAt(0) != '\'' && value.charAt(0) != '\"')
                || (value.charAt(0) != value.charAt(value.length() - 1))) {
            throw new IllegalArgumentException(String.format("Invalid quoted string %s", value));
        }

        return unescapeString(value.substring(1, value.length() - 1));
    }

    public static String unescapeString(String input) {
        StringBuffer sb = new StringBuffer();
        int size = input.length();
        for (int position = 0; position < size; position++) {
            char ch = input.charAt(position);
            if (ch == '\\') {
                position++;
                if (position >= size) {
                    throw new IllegalArgumentException("String ends with escape character");
                }
                ch = input.charAt(position);
                sb.append(switch (ch) {
                    case 'n' -> '\n';
                    case 't' -> '\t';
                    case 'b' -> '\b';
                    case 'r' -> '\r';
                    case 'f' -> '\f';
                    case '\\', '\'', '\"' -> ch;
                    case 'u' -> {
                        if (position + 4 >= size) {
                            throw new IllegalArgumentException("String ends with incomplete unicode character");
                        }
                        String hex = input.substring(position + 1, position + 5);
                        position += 4;
                        yield String.valueOf((char) Integer.parseInt(hex, 16));
                    }
                    default -> throw new IllegalArgumentException("Invalid escape sequence");
                });
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }
}
