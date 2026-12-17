package com.example.findcheapgas.ui.map;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.findcheapgas.R;
import com.example.findcheapgas.model.SearchOrigin;
import com.example.findcheapgas.model.SearchRadius;
import com.example.findcheapgas.util.CoordinateConverter;
import com.example.findcheapgas.util.DistanceCircle;
import com.kakao.vectormap.KakaoMap;
import com.kakao.vectormap.LatLng;
import com.kakao.vectormap.shape.MapPoints;
import com.kakao.vectormap.shape.PolygonOptions;
import com.kakao.vectormap.shape.PolygonStyle;
import com.kakao.vectormap.shape.ShapeLayer;
import com.kakao.vectormap.shape.ShapeManager;

import java.util.ArrayList;
import java.util.List;

/**
 * 내 위치를 중심으로 고른 반경(1km, 3km, 5km 중 하나)을 보여주는 원 하나. 검색한 장소나 지도 중심처럼
 * 다른 곳을 조회할 때는 원이 옮겨 다니지 않게 숨긴다.
 * 직선거리이고 반경 필터와 같은 방법으로 잰다. 지도 글자와 가격 마커가 그대로 읽히도록 안쪽을 투명한 하늘색으로 칠한다.
 */
class RadiusCircle {

    private static final int POINT_COUNT = 180;

    private final Context context;
    private final ShapeLayer layer;

    @Nullable
    private SearchRadius shownRadius;
    private double shownLatitude;
    private double shownLongitude;

    /** 지도에서 도형을 쓸 수 없으면 null을 돌려준다. */
    @Nullable
    static RadiusCircle create(Context context, KakaoMap map) {
        ShapeManager shapeManager = map.getShapeManager();
        ShapeLayer layer = shapeManager == null ? null : shapeManager.getLayer();
        return layer == null ? null : new RadiusCircle(context, layer);
    }

    private RadiusCircle(Context context, ShapeLayer layer) {
        this.context = context;
        this.layer = layer;
    }

    /** 이전 원을 지우고 다시 그린다. 내 위치 기준이 아니면 지우기만 하고, 위치와 반경이 그대로면 아무것도 하지 않는다. */
    void show(@Nullable SearchOrigin origin, @Nullable SearchRadius radius) {
        if (origin == null || radius == null) {
            return;
        }
        if (!origin.isUserLocation()) {
            if (shownRadius != null) {
                layer.removeAll();
                shownRadius = null;
            }
            return;
        }
        if (radius == shownRadius && origin.getLatitude() == shownLatitude
                && origin.getLongitude() == shownLongitude) {
            return;
        }
        shownRadius = radius;
        shownLatitude = origin.getLatitude();
        shownLongitude = origin.getLongitude();

        List<LatLng> points = new ArrayList<>(POINT_COUNT + 1);
        for (CoordinateConverter.Wgs84 point : DistanceCircle.points(shownLatitude, shownLongitude,
                radius.getMeters(), POINT_COUNT)) {
            points.add(LatLng.from(point.latitude, point.longitude));
        }
        points.add(points.get(0)); // 테두리 선은 저절로 닫히지 않으므로 첫 점으로 다시 잇는다.
        layer.removeAll();
        layer.addPolygon(PolygonOptions.from(MapPoints.fromLatLng(points), PolygonStyle.from(
                ContextCompat.getColor(context, R.color.map_radius_fill),
                context.getResources().getDimension(R.dimen.map_radius_line_width),
                ContextCompat.getColor(context, R.color.map_radius_line))));
    }
}
