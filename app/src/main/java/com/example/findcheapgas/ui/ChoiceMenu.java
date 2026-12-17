package com.example.findcheapgas.ui;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckedTextView;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.ListPopupWindow;
import androidx.core.content.ContextCompat;

import com.example.findcheapgas.R;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * 하나만 고르는 메뉴 (지도 탭의 유종, 반경, 정렬). 모서리가 둥근 카드가 누른 버튼 바로 아래에 뜨고,
 * 지금 고른 항목은 굵은 글자와 체크로 표시한다. 고르면 닫힌다.
 */
public final class ChoiceMenu {

    private ChoiceMenu() {
    }

    /** 메뉴를 띄우고, 화면이 없어질 때 닫을 수 있게 돌려준다. */
    @NonNull
    public static ListPopupWindow show(@NonNull View anchor, @NonNull List<String> labels, int checked,
                                       @NonNull IntConsumer onChoice) {
        Context context = anchor.getContext();
        Resources res = context.getResources();
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(context, R.layout.item_choice_menu, labels) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                CheckedTextView row = (CheckedTextView) super.getView(position, convertView, parent);
                row.setChecked(position == checked);
                row.setTypeface(AppFonts.of(context, position == checked ? Typeface.BOLD : Typeface.NORMAL));
                return row;
            }
        };

        ListPopupWindow popup = new ListPopupWindow(context);
        popup.setAnchorView(anchor);
        popup.setAdapter(adapter);
        popup.setModal(true);
        popup.setBackgroundDrawable(ContextCompat.getDrawable(context, R.drawable.bg_menu));
        popup.setContentWidth(Math.max(res.getDimensionPixelSize(R.dimen.menu_min_width), widestRow(context, adapter)));
        popup.setVerticalOffset(res.getDimensionPixelSize(R.dimen.menu_anchor_gap));
        popup.setDropDownGravity(isOnRightHalf(anchor) ? Gravity.END : Gravity.START);
        popup.setOnItemClickListener((parent, view, position, id) -> {
            popup.dismiss();
            onChoice.accept(position);
        });
        popup.show();
        // 첫 줄과 마지막 줄을 눌렀을 때의 물결 효과가 둥근 모서리 밖으로 나가지 않게 한다.
        if (popup.getListView() != null && popup.getListView().getParent() instanceof View) {
            ((View) popup.getListView().getParent()).setClipToOutline(true);
        }
        return popup;
    }

    /** 큰 글꼴에서도 글자가 잘리지 않게 가장 넓은 줄의 폭을 잰다. */
    private static int widestRow(Context context, ArrayAdapter<String> adapter) {
        FrameLayout parent = new FrameLayout(context);
        int unspecified = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int width = 0;
        for (int i = 0; i < adapter.getCount(); i++) {
            View row = adapter.getView(i, null, parent);
            row.measure(unspecified, unspecified);
            width = Math.max(width, row.getMeasuredWidth());
        }
        return width;
    }

    /** 화면 오른쪽에 있는 버튼(정렬)이면 메뉴의 오른쪽 끝을 버튼에 맞춘다. */
    private static boolean isOnRightHalf(View anchor) {
        int[] location = new int[2];
        anchor.getLocationInWindow(location);
        return location[0] + anchor.getWidth() / 2 > anchor.getRootView().getWidth() / 2;
    }
}
