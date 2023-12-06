package com.detornium.binss.serializers;

import com.detornium.binss.AbstractTest;
import com.detornium.binss.Binss;
import com.detornium.binss.annotations.EnumType;
import com.detornium.binss.annotations.ImplementedBy;
import com.detornium.binss.annotations.Order;
import com.detornium.binss.annotations.Type;
import lombok.Data;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.EnumSet;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ImplementedBySerializerTest extends AbstractTest {

    public enum TestEnum {
        A, B, C, D, E, F, G, H, I, J
    }

    @Data
    public static class EnumSetData {
        @Order(0)
        private @ImplementedBy(EnumSet.class) Set<@EnumType(Type.SIGNED_BYTE) TestEnum> testEnumSet;
    }

    @Test
    public void testImplementedByEnumSet() throws IOException {
        EnumSetData in = new EnumSetData();
        in.setTestEnumSet(EnumSet.of(
                TestEnum.A,
                TestEnum.B,
                TestEnum.C,
                TestEnum.D,
                TestEnum.E));

        Binss<EnumSetData> binss = new Binss<>(EnumSetData.class);
        EnumSetData out = writeRead(binss, binss, in);

        assertNotNull(out.getTestEnumSet());
        assertThat(out.getTestEnumSet(), instanceOf(EnumSet.class));
        assertEquals(in.getTestEnumSet(), out.getTestEnumSet());
    }
}
