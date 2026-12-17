package com.example.findcheapgas.ui.map;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.findcheapgas.R;
import com.example.findcheapgas.model.SearchOrigin;
import com.example.findcheapgas.model.SearchRadius;
import com.example.findcheapgas.ui.AppFonts;
import com.example.findcheapgas.util.CoordinateConverter;
import com.example.findcheapgas.util.DistanceCircle;
import com.kakao.vectormap.KakaoMap;
import com.kakao.vectormap.LatLng;
import com.kakao.vectormap.label.CompetitionType;
import com.kakao.vectormap.label.LabelLayer;
import com.kakao.vectormap.label.LabelLayerOptions;
import com.kakao.vectormap.label.LabelManager;
import com.kakao.vectormap.label.LabelOptions;
import com.kakao.vectormap.label.LabelStyle;
import com.kakao.vectormap.label.LabelStyles;
import com.kakao.vectormap.shape.MapPoints;
import com.kakao.vectormap.shape.PolygonOptions;
import com.kakao.vectormap.shape.PolygonStyle;
import com.kakao.vectormap.shape.ShapeLayer;
import com.kakao.vectormap.shape.ShapeManager;

import java.util.ArrayList;
import java.util.List;

/**
 * 조회 위치를 중심으로 한 거리 원 (1km, 3km, 5km). 고른 반경까지만 그린다 (5km면 3개, 1km면 1개).
 * 직선거리이고 반경 필터와 같은 방법으로 잰다. 가격 마커가 묻히지 않도록 얇은 선과 작은 글자만 쓰고,
 * 글자는 원의 북쪽 끝에, 가격 마커보다 아래에 그린다.
 */
class RadiusCircles {

    private static final String LABEL_LAYER_ID = "radius_labels";
    private static final int POINT_COUNT = 120;

    private final Context context;
    private final LabelManager labelManager;
    private final ShapeLayer shapeLayer;
    private final LabelLayer labelLayer;

    @Nullable
    private SearchRadius shownRadius;
    private double shownLatitude;
    private double shownLongitude;

    /** 지도에서 도형이나 라벨을 쓸 수 없으면 null을 돌려준다. */
    @Nullable
    static RadiusCircles create(Context context, KakaoMap map) {
        ShapeManager shapeManager = map.getShapeManager();
        LabelManager labelManager = map.getLabelManager();
        if (shapeManager == null || labelManager == null) {
            return null;
        }
        ShapeLayer shapeLayer = shapeManager.getLayer();
        // 가격 마커 레이어(DEFAULT_Z_ORDER - 1)보다 아래에 그린다.
        LabelLayer labelLayer = labelManager.addLayer(LabelLayerOptions.from(LABEL_LAYER_ID)
                .setCompetitionType(CompetitionType.None)
                .setZOrder(LabelManager.DEFAULT_Z_ORDER - 2));
        if (shapeLayer == null || labelLayer == null) {
            return null;
        }
        return new RadiusCircles(context, labelManager, shapeLayer, labelLayer);
    }

    private RadiusCircles(Context context, LabelManager labelManager, ShapeLayer shapeLayer, LabelLayer labelLayer) {
        this.context = context;
        this.labelManager = labelManager;
        this.shapeLayer = shapeLayer;
        this.labelLayer = labelLayer;
    }

    /** 이전 원을 지우고 다시 그린다. 위치와 반경이 그대로면 아무것도 하지 않는다. */
    void show(@Nullable SearchOrigin origin, @Nullable SearchRadius radius) {
        if (origin == null || radius == null) {
            return;
        }
        if (radius == shownRadius && origin.getLatitude() == shownLatitude
                && origin.getLongitude() == shownLongitude) {
            return;
        }
        shownRadius = radius;
        shownLatitude = origin.getLatitude();
        shownLongitude = origin.getLongitude();

        shapeLayer.removeAll();
        labelLayer.removeAll();
        for (SearchRadius each : SearchRadius.values()) {
            if (each.getMeters() <= radius.getMeters()) {
                addCircle(each);
            }
        }
    }

    private void addCircle(SearchRadius radius) {
        List<LatLng> points = new ArrayList<>(POINT_COUNT);
        for (CoordinateConverter.Wgs84 point : DistanceCircle.points(shownLatitude, shownLongitude,
                radius.getMeters(), POINT_COUNT)) {
            points.add(LatLng.from(point.latitude, point.longitude));
        }
        float lineWidth = context.getResources().getDimension(R.dimen.map_radius_line_width);
        shapeLayer.addPolygon(PolygonOptions.from(MapPoints.fromLatLng(points),
                PolygonStyle.from(Color.TRANSPARENT, lineWidth, color(R.color.map_radius_line))));
        // 첫 점이 원의 북쪽 끝이다.
        labelLayer.addLabel(LabelOptions.from(points.get(0))
                .setStyles(labelManager.addLabelStyles(LabelStyles.from(
                        LabelStyle.from(createLabelBitmap(radius.getLabel()))
                                .setAnchorPoint(0.5f, 0.5f)
                                .setApplyDpScale(false)))));
    }

    /** 지도 글자와 섞여도 읽히도록 흰 바탕의 둥근 칸에 거리를 쓴다. */
    private Bitmap createLabelBitmap(String text) {
        Resources res = context.getResources();
        float paddingH = res.getDimension(R.dimen.map_radius_label_padding_horizontal);
        float paddingV = res.getDimension(R.dimen.map_radius_label_padding_vertical);

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(res.getDimension(R.dimen.map_radius_label_text_size));
        textPaint.setTypeface(AppFonts.of(context, Typeface.BOLD));
        textPaint.setColor(color(R.color.map_radius_label_text));
        Paint.FontMetrics metrics = textPaint.getFontMetrics();

        int width = (int) Math.ceil(textPaint.measureText(text) + paddingH * 2);
        int height = (int) Math.ceil(metrics.descent - metrics.ascent + paddingV * 2);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(color(R.color.map_radius_label_background));
        canvas.drawRoundRect(0, 0, width, height, height / 2f, height / 2f, fill);
        canvas.drawText(text, paddingH, paddingV - metrics.ascent, textPaint);
        return bitmap;
    }

    private int color(int resId) {
        return ContextCompat.getColor(context, resId);
    }
}
