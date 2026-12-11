package unit_tests;

import static org.junit.Assert.*;

import crc.BitStuffing;
import dataStream.DataStreamVector;
import org.junit.Test;

public class BitStuffingTest {

    @Test
    public void testEncodeCourt() {
        DataStreamVector dataBitVector = DataStreamVector.stringToBit("11111");
        DataStreamVector result = BitStuffing.encodeBitStuffing(dataBitVector);

        assertEquals(result.stringToBit(), "111110");
    }

    @Test
    public void testEncodeLong() {
        DataStreamVector dataBitVector = DataStreamVector.stringToBit("1111111111");
        DataStreamVector result = BitStuffing.encodeBitStuffing(dataBitVector);

        assertEquals(result.stringToBit(), "111110111110");
    }

    @Test
    public void testEncodeFinCourt() {
        DataStreamVector dataBitVector = DataStreamVector.stringToBit("111110101");
        DataStreamVector result = BitStuffing.encodeBitStuffing(dataBitVector);

        assertEquals(result.stringToBit(), "1111100101");
    }

    @Test
    public void testEncodeFinLong() {
        DataStreamVector dataBitVector = DataStreamVector.stringToBit("111111111111111111111111111111111111111111111111110101");
        DataStreamVector result = BitStuffing.encodeBitStuffing(dataBitVector);

        assertEquals(result.stringToBit(), "1111101111101111101111101111101111101111101111101111101111100101");
    }

    @Test
    public void testRienEncode() {
        DataStreamVector dataBitVector = DataStreamVector.stringToBit("01010101");
        DataStreamVector result = BitStuffing.encodeBitStuffing(dataBitVector);

        assertEquals(result.stringToBit(), "01010101");
    }

    @Test
    public void testDecodeCourt() {
        DataStreamVector dataBitVector = DataStreamVector.stringToBit("111110");
        DataStreamVector result = BitStuffing.decodeBitStuffing(dataBitVector);

        assertEquals(result.stringToBit(), "11111");
    }

    @Test
    public void testDecodeLong() {
        DataStreamVector dataBitVector = DataStreamVector.stringToBit("111110111110111110111110111110111110111110111110");
        DataStreamVector result = BitStuffing.decodeBitStuffing(dataBitVector);

        assertEquals(result.stringToBit(), "1111111111111111111111111111111111111111");
    }

    @Test
    public void testDecodingFin() {
        DataStreamVector dataBitVector = DataStreamVector.stringToBit("1111101111100101");
        DataStreamVector result = BitStuffing.decodeBitStuffing(dataBitVector);

        assertEquals(result.stringToBit(), "11111111110101");
    }

    @Test
    public void testRienDecoder() {
        DataStreamVector dataBitVector = DataStreamVector.stringToBit("0110110101010110");
        DataStreamVector result = BitStuffing.decodeBitStuffing(dataBitVector);

        assertEquals(result.stringToBit(), "0110110101010110");
    }

    @Test
    public void testEncodeTresLong() {
        byte[] byteArray = new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF };
        DataStreamVector dataBitVector1 = DataStreamVector.bufferToByte(byteArray);
        DataStreamVector dataBitVector2 = BitStuffing.encodeBitStuffing(dataBitVector1);
        DataStreamVector dataBitVector3 = BitStuffing.decodeBitStuffing(dataBitVector2);
        assertArrayEquals(byteArray, dataBitVector3.toBytes());
    }

}