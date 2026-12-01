package de.jeisfeld.lifx.lan.message;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.net.DatagramPacket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import org.junit.Test;

import de.jeisfeld.lifx.lan.type.Product;
import de.jeisfeld.lifx.lan.type.Vendor;

public class VersionMessageTest {
    @Test
    public void getVersionEncodesTheLanHeader() {
        GetVersion request = new GetVersion();
        request.setSourceId(0x12345678);
        request.setTargetAddress("d0:73:d5:01:02:03");
        request.setSequenceNumber((byte) 42);

        assertArrayEquals(new byte[]{
            36, 0, 0, 0x14, 0x78, 0x56, 0x34, 0x12,
            (byte) 0xd0, 0x73, (byte) 0xd5, 1, 2, 3, 0, 0,
            0, 0, 0, 0, 0, 0, 1, 42,
            0, 0, 0, 0, 0, 0, 0, 0, 32, 0, 0, 0
        }, request.getPackedMessage());
    }

    @Test
    public void stateVersionDecodesProductIdsFromTheLanPayload() {
        byte[] packet = new byte[48];
        ByteBuffer data = ByteBuffer.wrap(packet).order(ByteOrder.LITTLE_ENDIAN);
        data.putShort(0, (short) 48);
        data.putShort(2, (short) 0x1400);
        data.putShort(32, (short) 33);
        data.putInt(36, 1);
        data.putInt(40, 318);
        data.putInt(44, 0x12345678);

        StateVersion response = (StateVersion) ResponseMessage.createResponseMessage(new DatagramPacket(packet, packet.length));

        assertSame(Vendor.fromInt(1), response.getVendor());
        assertSame(Product.LIFX_COLOR_INTL_318, response.getProduct());
        assertEquals(0x12345678, response.getVersion());
    }
}
