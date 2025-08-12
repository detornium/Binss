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

package com.detornium.binss;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class AbstractTest {
    protected <T, R> R writeRead(Binss<T> binssWrite, Binss<R> binssRead, T in) throws IOException {
        byte[] output;

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            binssWrite.serialize(os, in);
            output = os.toByteArray();
        }

        assertNotNull(output);
        assertThat(output.length, greaterThan(0));

        try (ByteArrayInputStream is = new ByteArrayInputStream(output)) {
            return binssRead.deserialize(is);
        }
    }
}
