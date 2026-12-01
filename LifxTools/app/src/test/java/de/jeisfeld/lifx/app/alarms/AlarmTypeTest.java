package de.jeisfeld.lifx.app.alarms;

import static org.junit.Assert.assertSame;

import org.junit.Test;

import de.jeisfeld.lifx.app.alarms.Alarm.AlarmType;

public class AlarmTypeTest {
    @Test
    public void savedAlarmTypeIdsKeepTheirMeaning() {
        assertSame(AlarmType.STANDARD, AlarmType.fromInt(0));
        assertSame(AlarmType.STOP_MANUALLY, AlarmType.fromInt(1));
        assertSame(AlarmType.CYCLIC, AlarmType.fromInt(2));
        assertSame(AlarmType.STOP_SEQUENCE, AlarmType.fromInt(3));
        assertSame(AlarmType.STANDARD, AlarmType.fromInt(-1));
        assertSame(AlarmType.STANDARD, AlarmType.fromInt(4));
    }

    @Test
    public void primaryAlarmTypeSelectionSkipsTheStopSequence() {
        assertSame(AlarmType.STOP_MANUALLY, AlarmType.STANDARD.getNext());
        assertSame(AlarmType.CYCLIC, AlarmType.STOP_MANUALLY.getNext());
        assertSame(AlarmType.STANDARD, AlarmType.CYCLIC.getNext());
    }
}
