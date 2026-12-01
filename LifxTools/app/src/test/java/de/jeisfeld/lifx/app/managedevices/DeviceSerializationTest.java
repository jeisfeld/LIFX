package de.jeisfeld.lifx.app.managedevices;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;

import org.junit.Test;

import de.jeisfeld.lifx.lan.Light;
import de.jeisfeld.lifx.lan.type.Product;
import de.jeisfeld.lifx.lan.type.Vendor;

public class DeviceSerializationTest {
    @Test
    public void lightRetainsItsIdentityWhenSerializedForDeviceSelection() throws Exception {
        Light light = new Light("D0:73:D5:01:02:03", InetAddress.getLoopbackAddress(),
                56700, 25, Vendor.LIFX, Product.LIFX_A19, 1, "Desk", null);
        light.setParameter(DeviceRegistry.DEVICE_ID, 4);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(light);
        }
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            Light restored = (Light) input.readObject();
            restored.endAnimation(false);

            assertEquals("Desk", restored.getLabel());
            assertEquals(light.getTargetAddress(), restored.getTargetAddress());
            assertEquals(light.getInetAddress(), restored.getInetAddress());
            assertSame(Product.LIFX_A19, restored.getProduct());
            assertEquals(4, restored.getParameter(DeviceRegistry.DEVICE_ID));
        }
    }
}
