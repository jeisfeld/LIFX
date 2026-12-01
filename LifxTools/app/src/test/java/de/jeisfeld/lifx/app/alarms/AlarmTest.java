package de.jeisfeld.lifx.app.alarms;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.Test;

import de.jeisfeld.lifx.app.alarms.Alarm.AlarmType;
import de.jeisfeld.lifx.app.alarms.Alarm.Step;

public class AlarmTest {
    @Test
    public void durationEndsAtTheLatestStepCompletion() {
        Step longTransition = new Step(1000L, 1, 5000L);
        Step laterStart = new Step(3000L, 2, 1000L);
        assertEquals(6000L, createAlarm(Arrays.asList(longTransition, laterStart)).getDuration());
    }

    @Test
    public void alarmWithoutStepsHasZeroDuration() {
        assertEquals(0L, createAlarm(Collections.emptyList()).getDuration());
    }

    private static Alarm createAlarm(final List<Step> steps) {
        return new Alarm(true, new Date(0), Collections.emptySet(), "Test alarm",
                steps, AlarmType.STANDARD, null, false);
    }
}
