package unit_tests;

import static org.junit.Assert.*;

import exceptions.CRCExecption;
import org.junit.Test;

import exceptions.DeserializationException;
import crc.*;
import dataStream.*;

public class FrameTest {

    @Test
    public void testTrameMessage() throws CRCExecption, DeserializationException {
        DataFrame f1 = DataFrame.newInfo((byte) 5, new Buffer(
                "jsdkfje sdahfgjhfasfka askdjhgajks dkjh j\n\n jkashdkajshd         ;asdwakgasldls      89149p375253453*/534"));
        Buffer data = f1.serialize();

        DataFrame f2 = DataFrame.deserialize(data);

        assertEquals(f1.type, DataFrame.TYPE_INFO);
        assertEquals(f2.num, 5);
        assertEquals(new String(f2.data.toBytes()),
                "jsdkfje sdahfgjhfasfka askdjhgajks dkjh j\n\n jkashdkajshd         ;asdwakgasldls      89149p375253453*/534");
    }

    @Test
    public void testTrameConnexion() throws CRCExecption, DeserializationException {
        DataFrame f1 = DataFrame.connect(5);
        Buffer data = f1.serialize();

        DataFrame f2 = DataFrame.deserialize(data);

        assertEquals(f1.type, DataFrame.TYPE_CONNECTION);
        assertEquals(f2.num, 5);
    }

    @Test
    public void testTrameBitStuffing() throws CRCExecption, DeserializationException {
        Buffer payload = Buffer.pushMultiple((byte) 0xFF, 20);
        DataFrame f1 = DataFrame.newInfo((byte) 5, payload);
        Buffer data = f1.serialize();

        DataFrame f2 = DataFrame.deserialize(data);

        assertEquals(DataStreamVector.bufferToByte(new byte[] { (byte) 0xFF }).stringToBit(), "11111111");
        assertEquals(f1.type, DataFrame.TYPE_INFO);
        assertEquals(f2.num, 5);
        assertEquals(payload, f2.data);
    }

    @Test(expected = CRCExecption.class)
    public void testTrameCorrompue() throws CRCExecption, DeserializationException {
        Buffer payload = Buffer.pushMultiple((byte) 0xFF, 20);
        DataFrame f1 = DataFrame.newInfo((byte) 5, payload);
        Buffer data = f1.serialize();

        data.set(5, (byte) 8); // melange les donnees

        DataFrame f2 = DataFrame.deserialize(data);
    }

    @Test(expected = DeserializationException.class)
    public void testTrameFagnonCorrompu() throws CRCExecption, DeserializationException {
        Buffer payload = Buffer.pushMultiple((byte) 0xFF, 20);
        DataFrame f1 = DataFrame.newInfo((byte) 5, payload);
        Buffer data = f1.serialize();

        data.set(0, (byte) 0); //Trame.FRAME_FLAG

        DataFrame f2 = DataFrame.deserialize(data);
    }

    @Test(expected = DeserializationException.class)
    public void testTrameFagnonCorrompu2() throws CRCExecption, DeserializationException {
        Buffer payload = Buffer.pushMultiple((byte) 0xFF, 20);
        DataFrame f1 = DataFrame.newInfo((byte) 5, payload);
        Buffer data = f1.serialize();

        data.set(0, (byte) 0); // Trame.FRAME_FLAG

        DataFrame f2 = DataFrame.deserialize(data);
    }

}
