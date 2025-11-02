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

package com.detornium.binss.util;

import com.detornium.binss.providers.ValueConverter;

import java.lang.reflect.Array;

public final class ArrayUtils {

    private ArrayUtils() {
    }

    @SuppressWarnings("unchecked")
    public static <I, O> O[] convertArray(I[] input, Class<O> outputClass, ValueConverter<I, O> converter) {
        if (input == null) {
            return null;
        }

        O[] output = (O[]) Array.newInstance(outputClass, input.length);
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = converter.convert(input[idx]);
        }

        return output;
    }

    public static <I> long[] convertToLongArray(I[] input, ValueConverter<I, Long> converter) {
        return convertToLongArray(input, converter, 0L);
    }

    public static <I> long[] convertToLongArray(I[] input, ValueConverter<I, Long> converter, long nullValue) {
        if (input == null) {
            return null;
        }

        long[] output = new long[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            I i = input[idx];
            output[idx] = i == null ? nullValue : converter.convert(i);
        }

        return output;
    }

    public static long[] convertToLongArray(Long[] input) {
        return convertToLongArray(input, 0L);
    }

    public static long[] convertToLongArray(Long[] input, long nullValue) {
        if (input == null) {
            return null;
        }

        long[] output = new long[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            Long i = input[idx];
            output[idx] = i == null ? nullValue : i;
        }

        return output;
    }

    public static <I> int[] convertToIntArray(I[] input, ValueConverter<I, Integer> converter) {
        return convertToIntArray(input, converter, 0);
    }

    public static <I> int[] convertToIntArray(I[] input, ValueConverter<I, Integer> converter, int nullValue) {
        if (input == null) {
            return null;
        }

        int[] output = new int[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            I i = input[idx];
            output[idx] = i == null ? nullValue : converter.convert(i);
        }

        return output;
    }

    public static int[] convertToIntArray(Integer[] input) {
        return convertToIntArray(input, 0);
    }

    public static int[] convertToIntArray(Integer[] input, int nullValue) {
        if (input == null) {
            return null;
        }

        int[] output = new int[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            Integer i = input[idx];
            output[idx] = i == null ? nullValue : i;
        }

        return output;
    }

    public static <I> short[] convertToShortArray(I[] input, ValueConverter<I, Short> converter) {
        return convertToShortArray(input, converter, (short) 0);
    }

    public static <I> short[] convertToShortArray(I[] input, ValueConverter<I, Short> converter, short nullValue) {
        if (input == null) {
            return null;
        }

        short[] output = new short[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            I i = input[idx];
            output[idx] = i == null ? nullValue : converter.convert(i);
        }

        return output;
    }

    public static short[] convertToShortArray(Short[] input) {
        return convertToShortArray(input, (short) 0);
    }

    public static short[] convertToShortArray(Short[] input, short nullValue) {
        if (input == null) {
            return null;
        }

        short[] output = new short[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            Short i = input[idx];
            output[idx] = i == null ? nullValue : i;
        }

        return output;
    }

    public static <I> byte[] convertToByteArray(I[] input, ValueConverter<I, Byte> converter) {
        return convertToByteArray(input, converter, (byte) 0);
    }

    public static <I> byte[] convertToByteArray(I[] input, ValueConverter<I, Byte> converter, byte nullValue) {
        if (input == null) {
            return null;
        }

        byte[] output = new byte[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            I i = input[idx];
            output[idx] = i == null ? nullValue : converter.convert(i);
        }

        return output;
    }

    public static byte[] convertToByteArray(Byte[] input) {
        return convertToByteArray(input, (byte) 0);
    }

    public static byte[] convertToByteArray(Byte[] input, byte nullValue) {
        if (input == null) {
            return null;
        }

        byte[] output = new byte[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            Byte i = input[idx];
            output[idx] = i == null ? nullValue : i;
        }

        return output;
    }

    public static <I> float[] convertToFloatArray(I[] input, ValueConverter<I, Float> converter) {
        return convertToFloatArray(input, converter, 0f);
    }

    public static <I> float[] convertToFloatArray(I[] input, ValueConverter<I, Float> converter, float nullValue) {
        if (input == null) {
            return null;
        }

        float[] output = new float[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            I i = input[idx];
            output[idx] = i == null ? nullValue : converter.convert(i);
        }

        return output;
    }

    public static float[] convertToFloatArray(Float[] input) {
        return convertToFloatArray(input, 0f);
    }

    public static float[] convertToFloatArray(Float[] input, float nullValue) {
        if (input == null) {
            return null;
        }

        float[] output = new float[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            Float i = input[idx];
            output[idx] = i == null ? nullValue : i;
        }

        return output;
    }

    public static <I> double[] convertToDoubleArray(I[] input, ValueConverter<I, Double> converter) {
        return convertToDoubleArray(input, converter, 0d);
    }

    public static <I> double[] convertToDoubleArray(I[] input, ValueConverter<I, Double> converter, double nullValue) {
        if (input == null) {
            return null;
        }

        double[] output = new double[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            I i = input[idx];
            output[idx] = i == null ? nullValue : converter.convert(i);
        }

        return output;
    }

    public static double[] convertToDoubleArray(Double[] input) {
        return convertToDoubleArray(input, 0d);
    }

    public static double[] convertToDoubleArray(Double[] input, double nullValue) {
        if (input == null) {
            return null;
        }

        double[] output = new double[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            Double i = input[idx];
            output[idx] = i == null ? nullValue : i;
        }

        return output;
    }

    public static <I> boolean[] convertToBooleanArray(I[] input, ValueConverter<I, Boolean> converter) {
        return convertToBooleanArray(input, converter, false);
    }

    public static <I> boolean[] convertToBooleanArray(I[] input, ValueConverter<I, Boolean> converter, boolean nullValue) {
        if (input == null) {
            return null;
        }

        boolean[] output = new boolean[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            I i = input[idx];
            output[idx] = i == null ? nullValue : converter.convert(i);
        }

        return output;
    }

    public static boolean[] convertToBooleanArray(Boolean[] input) {
        return convertToBooleanArray(input, false);
    }

    public static boolean[] convertToBooleanArray(Boolean[] input, boolean nullValue) {
        if (input == null) {
            return null;
        }

        boolean[] output = new boolean[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            Boolean i = input[idx];
            output[idx] = i == null ? nullValue : i;
        }

        return output;
    }

    public static <O> O[] convertToObjectsArray(long[] input, Class<O> outputClass, ValueConverter<Long, O> converter) {
        if (input == null) {
            return null;
        }

        O[] output = (O[]) Array.newInstance(outputClass, input.length);
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = converter.convert(input[idx]);
        }

        return output;
    }

    public static Long[] convertToObjectsArray(long[] input) {
        if (input == null) {
            return null;
        }

        Long[] output = new Long[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static <O> O[] convertToObjectsArray(int[] input, Class<O> outputClass, ValueConverter<Integer, O> converter) {
        if (input == null) {
            return null;
        }

        O[] output = (O[]) Array.newInstance(outputClass, input.length);
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = converter.convert(input[idx]);
        }

        return output;
    }

    public static Integer[] convertToObjectsArray(int[] input) {
        if (input == null) {
            return null;
        }

        Integer[] output = new Integer[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static <O> O[] convertToObjectsArray(short[] input, Class<O> outputClass, ValueConverter<Short, O> converter) {
        if (input == null) {
            return null;
        }

        O[] output = (O[]) Array.newInstance(outputClass, input.length);
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = converter.convert(input[idx]);
        }

        return output;
    }

    public static Short[] convertToObjectsArray(short[] input) {
        if (input == null) {
            return null;
        }

        Short[] output = new Short[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static <O> O[] convertToObjectsArray(byte[] input, Class<O> outputClass, ValueConverter<Byte, O> converter) {
        if (input == null) {
            return null;
        }

        O[] output = (O[]) Array.newInstance(outputClass, input.length);
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = converter.convert(input[idx]);
        }

        return output;
    }

    public static Byte[] convertToObjectsArray(byte[] input) {
        if (input == null) {
            return null;
        }

        Byte[] output = new Byte[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static <O> O[] convertToObjectsArray(float[] input, Class<O> outputClass, ValueConverter<Float, O> converter) {
        if (input == null) {
            return null;
        }

        O[] output = (O[]) Array.newInstance(outputClass, input.length);
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = converter.convert(input[idx]);
        }

        return output;
    }

    public static Float[] convertToObjectsArray(float[] input) {
        if (input == null) {
            return null;
        }

        Float[] output = new Float[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static <O> O[] convertToObjectsArray(double[] input, Class<O> outputClass, ValueConverter<Double, O> converter) {
        if (input == null) {
            return null;
        }

        O[] output = (O[]) Array.newInstance(outputClass, input.length);
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = converter.convert(input[idx]);
        }

        return output;
    }

    public static Double[] convertToObjectsArray(double[] input) {
        if (input == null) {
            return null;
        }

        Double[] output = new Double[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static <O> O[] convertToObjectsArray(boolean[] input, Class<O> outputClass, ValueConverter<Boolean, O> converter) {
        if (input == null) {
            return null;
        }

        O[] output = (O[]) Array.newInstance(outputClass, input.length);
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = converter.convert(input[idx]);
        }

        return output;
    }

    public static Boolean[] convertToObjectsArray(boolean[] input) {
        if (input == null) {
            return null;
        }

        Boolean[] output = new Boolean[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static long[] convertIntToLongArray(int[] input) {
        if (input == null) {
            return null;
        }

        long[] output = new long[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static int[] convertLongToIntArray(long[] input) {
        if (input == null) {
            return null;
        }

        int[] output = new int[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (int) input[idx];
        }

        return output;
    }

    public static long[] convertShortToLongArray(short[] input) {
        if (input == null) {
            return null;
        }

        long[] output = new long[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static short[] convertLongToShortArray(long[] input) {
        if (input == null) {
            return null;
        }

        short[] output = new short[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (short) input[idx];
        }

        return output;
    }

    public static long[] convertByteToLongArray(byte[] input) {
        if (input == null) {
            return null;
        }

        long[] output = new long[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static byte[] convertLongToByteArray(long[] input) {
        if (input == null) {
            return null;
        }

        byte[] output = new byte[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (byte) input[idx];
        }

        return output;
    }

    public static long[] convertFloatToLongArray(float[] input) {
        if (input == null) {
            return null;
        }

        long[] output = new long[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (long) input[idx];
        }

        return output;
    }

    public static float[] convertLongToFloatArray(long[] input) {
        if (input == null) {
            return null;
        }

        float[] output = new float[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (float) input[idx];
        }

        return output;
    }

    public static long[] convertDoubleToLongArray(double[] input) {
        if (input == null) {
            return null;
        }

        long[] output = new long[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (long) input[idx];
        }

        return output;
    }

    public static double[] convertLongToDoubleArray(long[] input) {
        if (input == null) {
            return null;
        }

        double[] output = new double[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (double) input[idx];
        }

        return output;
    }

    public static long[] convertBooleanToLongArray(boolean[] input) {
        if (input == null) {
            return null;
        }

        long[] output = new long[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] ? 1 : 0;
        }

        return output;
    }

    public static boolean[] convertLongToBooleanArray(long[] input) {
        if (input == null) {
            return null;
        }

        boolean[] output = new boolean[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] != 0;
        }

        return output;
    }

    public static int[] convertShortToIntArray(short[] input) {
        if (input == null) {
            return null;
        }

        int[] output = new int[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static short[] convertIntToShortArray(int[] input) {
        if (input == null) {
            return null;
        }

        short[] output = new short[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (short) input[idx];
        }

        return output;
    }

    public static int[] convertByteToIntArray(byte[] input) {
        if (input == null) {
            return null;
        }

        int[] output = new int[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static byte[] convertIntToByteArray(int[] input) {
        if (input == null) {
            return null;
        }

        byte[] output = new byte[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (byte) input[idx];
        }

        return output;
    }

    public static int[] convertFloatToIntArray(float[] input) {
        if (input == null) {
            return null;
        }

        int[] output = new int[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (int) input[idx];
        }

        return output;
    }

    public static float[] convertIntToFloatArray(int[] input) {
        if (input == null) {
            return null;
        }

        float[] output = new float[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (float) input[idx];
        }

        return output;
    }

    public static int[] convertDoubleToIntArray(double[] input) {
        if (input == null) {
            return null;
        }

        int[] output = new int[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (int) input[idx];
        }

        return output;
    }

    public static double[] convertIntToDoubleArray(int[] input) {
        if (input == null) {
            return null;
        }

        double[] output = new double[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (double) input[idx];
        }

        return output;
    }

    public static int[] convertBooleanToIntArray(boolean[] input) {
        if (input == null) {
            return null;
        }

        int[] output = new int[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] ? 1 : 0;
        }

        return output;
    }

    public static boolean[] convertIntToBooleanArray(int[] input) {
        if (input == null) {
            return null;
        }

        boolean[] output = new boolean[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] != 0;
        }

        return output;
    }

    public static short[] convertByteToShortArray(byte[] input) {
        if (input == null) {
            return null;
        }

        short[] output = new short[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx];
        }

        return output;
    }

    public static byte[] convertShortToByteArray(short[] input) {
        if (input == null) {
            return null;
        }

        byte[] output = new byte[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (byte) input[idx];
        }

        return output;
    }

    public static short[] convertFloatToShortArray(float[] input) {
        if (input == null) {
            return null;
        }

        short[] output = new short[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (short) input[idx];
        }

        return output;
    }

    public static float[] convertShortToFloatArray(short[] input) {
        if (input == null) {
            return null;
        }

        float[] output = new float[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (float) input[idx];
        }

        return output;
    }

    public static short[] convertDoubleToShortArray(double[] input) {
        if (input == null) {
            return null;
        }

        short[] output = new short[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (short) input[idx];
        }

        return output;
    }

    public static double[] convertShortToDoubleArray(short[] input) {
        if (input == null) {
            return null;
        }

        double[] output = new double[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (double) input[idx];
        }

        return output;
    }

    public static short[] convertBooleanToShortArray(boolean[] input) {
        if (input == null) {
            return null;
        }

        short[] output = new short[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] ? (short) 1 : (short) 0;
        }

        return output;
    }

    public static boolean[] convertShortToBooleanArray(short[] input) {
        if (input == null) {
            return null;
        }

        boolean[] output = new boolean[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] != 0;
        }

        return output;
    }

    public static byte[] convertFloatToByteArray(float[] input) {
        if (input == null) {
            return null;
        }

        byte[] output = new byte[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (byte) input[idx];
        }

        return output;
    }

    public static float[] convertByteToFloatArray(byte[] input) {
        if (input == null) {
            return null;
        }

        float[] output = new float[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (float) input[idx];
        }

        return output;
    }

    public static byte[] convertDoubleToByteArray(double[] input) {
        if (input == null) {
            return null;
        }

        byte[] output = new byte[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (byte) input[idx];
        }

        return output;
    }

    public static double[] convertByteToDoubleArray(byte[] input) {
        if (input == null) {
            return null;
        }

        double[] output = new double[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (double) input[idx];
        }

        return output;
    }

    public static byte[] convertBooleanToByteArray(boolean[] input) {
        if (input == null) {
            return null;
        }

        byte[] output = new byte[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] ? (byte) 1 : (byte) 0;
        }

        return output;
    }

    public static boolean[] convertByteToBooleanArray(byte[] input) {
        if (input == null) {
            return null;
        }

        boolean[] output = new boolean[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] != 0;
        }

        return output;
    }

    public static float[] convertDoubleToFloatArray(double[] input) {
        if (input == null) {
            return null;
        }

        float[] output = new float[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (float) input[idx];
        }

        return output;
    }

    public static double[] convertFloatToDoubleArray(float[] input) {
        if (input == null) {
            return null;
        }

        double[] output = new double[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = (double) input[idx];
        }

        return output;
    }

    public static float[] convertBooleanToFloatArray(boolean[] input) {
        if (input == null) {
            return null;
        }

        float[] output = new float[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] ? 1f : 0f;
        }

        return output;
    }

    public static boolean[] convertFloatToBooleanArray(float[] input) {
        if (input == null) {
            return null;
        }

        boolean[] output = new boolean[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] != 0f;
        }

        return output;
    }

    public static double[] convertBooleanToDoubleArray(boolean[] input) {
        if (input == null) {
            return null;
        }

        double[] output = new double[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] ? 1d : 0d;
        }

        return output;
    }

    public static boolean[] convertDoubleToBooleanArray(double[] input) {
        if (input == null) {
            return null;
        }

        boolean[] output = new boolean[input.length];
        for (int idx = 0; idx < input.length; idx++) {
            output[idx] = input[idx] != 0d;
        }

        return output;
    }

}
