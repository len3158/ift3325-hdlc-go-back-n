package unit_tests;

import static org.junit.Assert.assertEquals;

import dataStream.DataStreamVector;
import dataStream.DataFrame;
import org.junit.Test;


public class BitVectorTest {

    @Test
    public void testEncodeFagnonTrame() {
        DataStreamVector bv1 = DataStreamVector.bufferToByte(new byte[] { DataFrame.FRAME_FLAG });
        assertEquals(bv1.stringToBit(), "01111110");
    }

    @Test
    public void testBitToString() {
        DataStreamVector bv1 = new DataStreamVector();
        bv1.push(true, false, false, true);

        DataStreamVector bv2 = DataStreamVector.stringToBit("1001");

        assertEquals(bv1, bv2);
    }

}
