package com.pi4j.boardinfoservice.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConverterTest {

    @Test
    void intToHexColorPadsToSixDigits() {
        assertEquals("#000000", Converter.intToHexColor(0));
        assertEquals("#0000ff", Converter.intToHexColor(255));
        assertEquals("#ff8800", Converter.intToHexColor(0xff8800));
    }

    @Test
    void padLeftZerosPadsShortInput() {
        assertEquals("0001", Converter.padLeftZeros("1", 4));
    }

    @Test
    void padLeftZerosKeepsLongInput() {
        assertEquals("12345", Converter.padLeftZeros("12345", 4));
        assertEquals("1234", Converter.padLeftZeros("1234", 4));
    }
}
