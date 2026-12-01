package de.jeisfeld.lifx.app.scenes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import de.jeisfeld.lifx.app.Application;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = Application.class)
public class ScenePersistenceTest {
    @Test
    public void savedSceneRestoresOrderedStepsAndTheirColorReferences() {
        Scene.Step late = new Scene.Step(3000L, 22, 400L);
        Scene.Step early = new Scene.Step(1000L, 21, 200L);

        Scene saved = SceneRegistry.getInstance().addOrUpdate(
                new Scene("Evening", new ArrayList<>(Arrays.asList(late, early))));
        Scene restored = new Scene(saved.getId());

        assertTrue(saved.getId() > 0);
        assertEquals("Evening", restored.getName());
        assertEquals(saved.getSteps(), restored.getSteps());
        assertEquals(2, restored.getSteps().size());
        Scene.Step first = restored.getSteps().get(0);
        Scene.Step second = restored.getSteps().get(1);
        assertEquals(21, first.getStoredColorId());
        assertEquals(1000L, first.getDelay());
        assertEquals(200L, first.getDuration());
        assertEquals(22, second.getStoredColorId());
        assertEquals(3000L, second.getDelay());
        assertEquals(400L, second.getDuration());
        assertNotEquals(first.getId(), second.getId());
    }
}
