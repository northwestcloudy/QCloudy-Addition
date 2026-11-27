package cloudy.autume.addition.config;

import org.junit.jupiter.api.Test;
import com.mojang.blaze3d.platform.InputConstants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class IntegrationScanConfirmScreenTest {
    @Test
    void confirmationCopyMatchesTheIndependentScanScope() {
        assertEquals("config.integration.scan.confirm.settings",
                IntegrationScanConfirmScreen.detailKey(UnifiedModIntegration.ScanView.SETTINGS));
        assertEquals("config.integration.scan.confirm.hud",
                IntegrationScanConfirmScreen.detailKey(UnifiedModIntegration.ScanView.HUD));
    }

    @Test
    void onlyEnterKeysConfirmFromTheKeyboard() {
        assertTrue(IntegrationScanConfirmScreen.confirmsWithKey(InputConstants.KEY_RETURN));
        assertTrue(IntegrationScanConfirmScreen.confirmsWithKey(InputConstants.KEY_NUMPADENTER));
        assertFalse(IntegrationScanConfirmScreen.confirmsWithKey(InputConstants.KEY_ESCAPE));
        assertFalse(IntegrationScanConfirmScreen.confirmsWithKey(InputConstants.KEY_SPACE));
    }
}
