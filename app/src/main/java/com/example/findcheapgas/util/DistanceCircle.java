package com.example.findcheapgas.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 조회 위치에서 같은 직선거리에 있는 점들 (지도 위 반경 원).
 * 반경 필터가 KATEC 좌표로 직선거리를 재므로 원도 KATEC에서 만든 뒤 WGS84로 바꾼다.
 * 그래서 원 안쪽에 있는 주유소와 그 반경으로 고른 목록이 어긋나지 않는다.
 */
public final class DistanceCircle {

    private DistanceCircle() {
    }

    /** 북쪽에서 시작해 시계 방향으로 같은 간격의 점 count개 */
    public static List<CoordinateConverter.Wgs84> points(double latitude, double longitude,
                                                         int radiusMeters, int count) {
        CoordinateConverter.Katec center = CoordinateConverter.toKatec(latitude, longitude);
        List<CoordinateConverter.Wgs84> points = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            points.add(CoordinateConverter.toWgs84(
                    center.x + radiusMeters * Math.sin(angle),
                    center.y + radiusMeters * Math.cos(angle)));
        }
        return points;
    }
}
