package de.jeisfeld.lifx.app.util;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import de.jeisfeld.lifx.app.Application;
import de.jeisfeld.lifx.app.R;
import de.jeisfeld.lifx.lan.type.Color;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = Application.class)
public class PreferenceBackupTest {
    @Test
    public void importingBackupRestoresTypedValuesAndRemovesNewKeys() throws Exception {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(Application.getAppContext());
        preferences.edit().putBoolean("test_boolean", true).putFloat("test_float", 0.75f).apply();
        PreferenceUtil.setIndexedSharedPreferenceColor(R.string.key_color_color, 31, Color.BLUE);
        PreferenceUtil.setIndexedSharedPreferenceByteArray(R.string.key_group_byte_id, 32, new byte[]{0, 42, -1});
        byte[] backup = PreferenceUtil.getPreferencesExportByteArray();

        preferences.edit().putBoolean("test_boolean", false).remove("test_float").putInt("test_new", 17).apply();
        PreferenceUtil.setIndexedSharedPreferenceColor(R.string.key_color_color, 31, Color.RED);
        PreferenceUtil.removeIndexedSharedPreference(R.string.key_group_byte_id, 32);

        PreferenceUtil.importFromByteArray(backup);

        assertTrue(preferences.getBoolean("test_boolean", false));
        assertEquals(0.75f, preferences.getFloat("test_float", 0), 0);
        assertEquals(Color.BLUE, PreferenceUtil.getIndexedSharedPreferenceColor(R.string.key_color_color, 31, Color.NONE));
        assertArrayEquals(new byte[]{0, 42, -1}, PreferenceUtil.getIndexedSharedPreferenceByteArray(R.string.key_group_byte_id, 32));
        assertFalse(preferences.contains("test_new"));
    }
}
