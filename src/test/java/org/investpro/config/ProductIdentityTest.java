package org.investpro.config;

import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

class ProductIdentityTest {
    @Test
    void officialIdentityIsConsistent() {
        assertEquals("TradeAdviser Professional", ProductIdentity.NAME);
        assertEquals("Multi-Asset Financial Workstation", ProductIdentity.DESCRIPTION);
        assertEquals("SOPOTEK, INC.", ProductIdentity.COMPANY);
        assertTrue(ProductIdentity.about().contains(ProductIdentity.TAGLINE));
        assertFalse(ProductIdentity.about().contains("InvestPro"));
    }

    @Test
    void packagedBrandIconIsAnActualImage() throws Exception {
        try (var stream = ProductIdentity.class.getClassLoader().getResourceAsStream(
                ProductIdentity.BRAND_ICON_RESOURCE)) {
            assertNotNull(stream);
            var image = ImageIO.read(stream);
            assertNotNull(image);
            assertEquals(384, image.getWidth());
            assertEquals(384, image.getHeight());
        }
    }

    @Test
    void windowTitleUsesOnlyActualWorkspaceNotConfiguredDefaultProvider() {
        assertEquals("TradeAdviser Professional | Trading Desk",
                ProductIdentity.windowTitle("Trading Desk"));
        assertEquals("TradeAdviser Professional", ProductIdentity.windowTitle(null));
        assertEquals("TradeAdviser Professional", ProductIdentity.windowTitle("  "));
        assertEquals("TradeAdviser Professional | Onboarding",
                ProductIdentity.windowTitle(" Onboarding "));
    }
}
