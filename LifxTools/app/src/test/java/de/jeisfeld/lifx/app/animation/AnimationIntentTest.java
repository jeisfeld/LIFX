package de.jeisfeld.lifx.app.animation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.os.Parcel;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import de.jeisfeld.lifx.lan.animation.MultizoneMoveDefinition.Direction;
import de.jeisfeld.lifx.lan.type.Color;
import de.jeisfeld.lifx.lan.type.MultizoneColors;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = android.app.Application.class)
public class AnimationIntentTest {
    @Test
    public void intentWithoutAnimationTypeIsIgnored() {
        assertNull(AnimationData.fromIntent(new Intent()));
    }

    @Test
    public void multizoneMoveSurvivesMarshallingThroughAnIntent() {
        Intent input = new Intent();
        new MultizoneMove(1200, 1.5, Direction.BACKWARD, new MultizoneColors.Fixed(Color.BLUE), true)
                .addToIntent(input);

        Parcel parcel = Parcel.obtain();
        try {
            input.writeToParcel(parcel, 0);
            parcel.setDataPosition(0);
            Intent restored = Intent.CREATOR.createFromParcel(parcel);
            restored.setExtrasClassLoader(AnimationData.class.getClassLoader());
            MultizoneMove animation = (MultizoneMove) AnimationData.fromIntent(restored);

            assertEquals(1200, animation.getDuration());
            assertEquals(Direction.BACKWARD, animation.getDirection());
            assertTrue(animation.isRunning());
            Intent roundTrip = new Intent();
            animation.addToIntent(roundTrip);
            assertEquals(1.5, roundTrip.getDoubleExtra(AnimationData.EXTRA_ANIMATION_STRETCH, 0), 0);
            MultizoneColors colors = roundTrip.getSerializableExtra(AnimationData.EXTRA_MULTIZONE_COLORS, MultizoneColors.class);
            assertEquals(Color.BLUE, colors.getColor(0, 4));
        }
        finally {
            parcel.recycle();
        }
    }
}
