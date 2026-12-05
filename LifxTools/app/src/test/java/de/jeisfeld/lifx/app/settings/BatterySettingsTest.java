package de.jeisfeld.lifx.app.settings;

import static org.junit.Assert.assertEquals;

import android.content.ActivityNotFoundException;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = android.app.Application.class)
public class BatterySettingsTest {
    @Test
    public void android17OpensTheBatteryPageForThisApp() {
        RecordingContext context = new RecordingContext(false);
        openAsAndroid17(context);

        assertEquals(1, context.intents.size());
        assertEquals("android.settings.VIEW_ADVANCED_POWER_USAGE_DETAIL", context.intents.get(0).getAction());
        assertEquals("package:" + context.getPackageName(), context.intents.get(0).getDataString());
    }

    @Test
    public void android17FallsBackToAppInfoWhenTheBatteryPageIsUnavailable() {
        RecordingContext context = new RecordingContext(true);
        openAsAndroid17(context);

        assertEquals(2, context.intents.size());
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, context.intents.get(1).getAction());
        assertEquals("package:" + context.getPackageName(), context.intents.get(1).getDataString());
    }

    @Test
    public void olderAndroidStillOpensTheExemptionPrompt() {
        RecordingContext context = new RecordingContext(false);
        SettingsFragment.openBatteryOptimizationSettings(context);

        assertEquals(1, context.intents.size());
        assertEquals(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, context.intents.get(0).getAction());
        assertEquals("package:" + context.getPackageName(), context.intents.get(0).getDataString());
    }

    private static void openAsAndroid17(final RecordingContext context) {
        int originalSdk = Build.VERSION.SDK_INT;
        ReflectionHelpers.setStaticField(Build.VERSION.class, "SDK_INT", Build.VERSION_CODES.CINNAMON_BUN);
        try {
            SettingsFragment.openBatteryOptimizationSettings(context);
        }
        finally {
            ReflectionHelpers.setStaticField(Build.VERSION.class, "SDK_INT", originalSdk);
        }
    }

    private static class RecordingContext extends ContextWrapper {
        private final List<Intent> intents = new ArrayList<>();
        private final boolean rejectFirstIntent;

        RecordingContext(final boolean rejectFirstIntent) {
            super(RuntimeEnvironment.getApplication());
            this.rejectFirstIntent = rejectFirstIntent;
        }

        @Override
        public void startActivity(final Intent intent) {
            intents.add(intent);
            if (rejectFirstIntent && intents.size() == 1) {
                throw new ActivityNotFoundException(intent.getAction());
            }
        }
    }
}
