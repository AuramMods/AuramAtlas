package art.arcane.auramatlas.client;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CompassHeadingTest {
    @Test
    public void thirdPersonTracksTheRenderedCameraOnEveryFrame() {
        CompassHeading heading = new CompassHeading();
        assertEquals(-80, heading.update(0, 40, true, -80), 0.0F);
        assertEquals(-80, heading.update(1, -170, true, -80), 0.0F);
        assertEquals(10, heading.update(2, -170, true, 10), 0.0F);
        assertEquals(179, heading.update(3, -170, true, 179), 0.0F);
        assertEquals(-179, heading.update(4, -170, true, -179), 0.0F);
    }

    @Test
    public void switchingPerspectivesDiscardsPendingFirstPersonMotion() {
        CompassHeading heading = new CompassHeading();
        assertEquals(20, heading.update(0, 20, false, 12), 0.0F);
        assertEquals(20, heading.update(1, 40, false, 12), 0.0F);
        assertEquals(-80, heading.update(2, 40, true, -80), 0.0F);
        assertEquals(85, heading.update(3, 85, false, 80), 0.0F);
        assertEquals(85, heading.update(4, 115, false, 110), 0.0F);
    }

    @Test
    public void deceleratesAndSettlesExactlyAfterHalfASecond() {
        CompassHeading heading = new CompassHeading();
        assertEquals(0, heading.update(0, 0, false, 0), 0.0F);
        assertEquals(0, heading.update(10, 90, false, 0), 0.0F);
        float first = heading.update(50_000_010, 90, false, 0);
        float next = heading.update(100_000_010, 90, false, 0);
        assertTrue(first > 0 && next > first && next - first < first);
        assertTrue(heading.update(499_000_010, 90, false, 0) < 90);
        assertEquals(90, heading.update(500_000_010, 90, false, 0), 0.0F);
    }

    @Test
    public void crossesNorthByTheShortestPathAndKeepsRetargetsContinuous() {
        CompassHeading heading = new CompassHeading();
        assertEquals(359, heading.update(0, 359, false, 0), 0.0F);
        assertEquals(359, heading.update(1, 1, false, 0), 0.0F);
        float crossing = heading.update(150_000_001, 1, false, 0);
        assertTrue(crossing > 360 && crossing < 361);
        assertEquals(crossing, heading.update(150_000_001, 20, false, 0), 0.0F);
        assertEquals(20, heading.update(650_000_001, 20, false, 0), 0.0F);
    }
}
