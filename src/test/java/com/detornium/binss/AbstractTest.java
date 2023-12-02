package com.detornium.binss;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class AbstractTest {
    protected  <T, R> R writeRead(Binss<T> binssWrite, Binss<R> binssRead, T in) throws IOException {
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
