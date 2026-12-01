package de.jeisfeld.lifx.lan.type;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

public class ProductTest {
    @Test
    public void productIdsAreUniqueAndResolveToTheirEnumValues() {
        Set<Integer> ids = new HashSet<>();
        for (Product product : Product.values()) {
            assertTrue(product.toString(), ids.add(product.getId()));
            assertSame(product, Product.fromId(product.getId()));
        }
        assertSame(Product.UNKNOWN, Product.fromId(Integer.MAX_VALUE));
    }

    @Test
    public void catalogDistinguishesSwitchesFromLightsWithButtons() {
        Product dimmer = Product.fromId(226);
        assertFalse(dimmer.isLight());
        assertTrue(dimmer.hasButtons());
        assertEquals(0, dimmer.getMinTemperature());

        Product floorLamp = Product.fromId(263);
        assertEquals("LIFX Floor Lamp Spot US", floorLamp.getName());
        assertTrue(floorLamp.isLight());
        assertTrue(floorLamp.isMatrix());
        assertTrue(floorLamp.hasButtons());
        assertEquals(1000, floorLamp.getMinTemperature());
        assertEquals(10000, floorLamp.getMaxTemperature());
    }

    @Test
    public void extendedMultizoneSupportsBothBuiltInAndFirmwareGatedProducts() {
        Date beforeUpgrade = new Date(1532997579999L);
        Date atUpgrade = new Date(1532997580000L);
        for (Product product : new Product[]{Product.LIFX_Z_2, Product.LIFX_BEAM}) {
            assertFalse(product.hasExtendedApi(beforeUpgrade));
            assertTrue(product.hasExtendedApi(atUpgrade));
        }

        Product permanentOutdoor = Product.fromId(279);
        assertTrue(permanentOutdoor.isMultizone());
        assertTrue(permanentOutdoor.hasExtendedApi(beforeUpgrade));
        assertFalse(Product.LIFX_Z.hasExtendedApi(atUpgrade));
    }
}
