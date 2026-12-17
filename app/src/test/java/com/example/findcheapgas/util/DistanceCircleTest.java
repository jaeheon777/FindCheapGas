package com.example.findcheapgas.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class DistanceCircleTest {

    // 강남역
    private static final double LATITUDE = 37.4979;
    private static final double LONGITUDE = 127.0276;

    @Test
    public void everyPointIsRadiusAwayFromCenter() {
        CoordinateConverter.Katec center = CoordinateConverter.toKatec(LATITUDE, LONGITUDE);
        for (int radius : new int[]{1000, 3000, 5000}) {
            List<CoordinateConverter.Wgs84> points = DistanceCircle.points(LATITUDE, LONGITUDE, radius, 120);
            assertEquals(120, points.size());
            for (CoordinateConverter.Wgs84 point : points) {
                CoordinateConverter.Katec katec = CoordinateConverter.toKatec(point.latitude, point.longitude);
                assertEquals(radius, CoordinateConverter.distanceMeters(center, katec.x, katec.y), 1.0);
            }
        }
    }

    @Test
    public void startsAtNorthAndGoesClockwise() {
        List<CoordinateConverter.Wgs84> points = DistanceCircle.points(LATITUDE, LONGITUDE, 3000, 4);

        // 위도 1도는 약 111km
        assertEquals(3000, (points.get(0).latitude - LATITUDE) * 111_000, 30);
        assertTrue(points.get(1).longitude > LONGITUDE);
        assertTrue(points.get(2).latitude < LATITUDE);
        assertTrue(points.get(3).longitude < LONGITUDE);
    }
}
