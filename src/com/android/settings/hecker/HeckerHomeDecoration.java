// SPDX-License-Identifier: Apache-2.0
package com.android.settings.hecker;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceGroupAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.android.settings.R;

/** Draw bordered terminal-style card sections behind the unchanged native preference rows. */
public final class HeckerHomeDecoration extends RecyclerView.ItemDecoration {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int card, border;
    private final float radius, stroke, inset;
    private final RectF bounds = new RectF();
    private final Path path = new Path();
    private final float[] corners = new float[8];

    public HeckerHomeDecoration(Context context) {
        card = context.getColor(R.color.hecker_home_card);
        border = context.getColor(R.color.hecker_home_separator);
        stroke = context.getResources().getDisplayMetrics().density;
        radius = stroke * 18;
        inset = 16 * stroke;
    }

    @Override public void onDraw(Canvas canvas, RecyclerView parent, RecyclerView.State state) {
        if (!(parent.getAdapter() instanceof PreferenceGroupAdapter)) return;
        PreferenceGroupAdapter adapter = (PreferenceGroupAdapter) parent.getAdapter();
        for (int n = 0; n < parent.getChildCount(); n++) {
            View view = parent.getChildAt(n);
            int position = parent.getChildAdapterPosition(view);
            if (position < 0) continue;
            Preference item = adapter.getItem(position);
            if (item == null || item instanceof PreferenceCategory || item.getParent() == null
                    || item instanceof HeckerBrandPreference) continue;
            Preference before = position > 0 ? adapter.getItem(position - 1) : null;
            Preference after = position + 1 < adapter.getItemCount() ? adapter.getItem(position + 1) : null;
            boolean first = before == null || before instanceof PreferenceCategory
                    || before.getParent() != item.getParent();
            boolean last = after == null || after instanceof PreferenceCategory
                    || after.getParent() != item.getParent();
            float top = first ? radius : 0;
            float bottom = last ? radius : 0;
            bounds.set(view.getLeft() + inset, view.getTop() + view.getTranslationY(),
                    view.getRight() - inset, view.getBottom() + view.getTranslationY());
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(card);
            if (!first && !last) {
                canvas.drawRect(bounds, paint);
            } else {
                for (int i = 0; i < 8; i++) corners[i] = i < 4 ? top : bottom;
                path.reset();
                path.addRoundRect(bounds, corners, Path.Direction.CW);
                canvas.drawPath(path, paint);
            }
            // Crisp terminal hairline borders matching Heckeroid Lab cards.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setColor(border);
            float half = stroke * 0.5f;
            if (first && last) {
                RectF outline = new RectF(bounds.left + half, bounds.top + half,
                        bounds.right - half, bounds.bottom - half);
                canvas.drawRoundRect(outline, radius, radius, paint);
            } else if (first) {
                path.reset();
                path.moveTo(bounds.left + half, bounds.bottom);
                path.lineTo(bounds.left + half, bounds.top + radius);
                path.quadTo(bounds.left + half, bounds.top + half,
                        bounds.left + radius, bounds.top + half);
                path.lineTo(bounds.right - radius, bounds.top + half);
                path.quadTo(bounds.right - half, bounds.top + half,
                        bounds.right - half, bounds.top + radius);
                path.lineTo(bounds.right - half, bounds.bottom);
                canvas.drawPath(path, paint);
            } else if (last) {
                path.reset();
                path.moveTo(bounds.left + half, bounds.top);
                path.lineTo(bounds.left + half, bounds.bottom - radius);
                path.quadTo(bounds.left + half, bounds.bottom - half,
                        bounds.left + radius, bounds.bottom - half);
                path.lineTo(bounds.right - radius, bounds.bottom - half);
                path.quadTo(bounds.right - half, bounds.bottom - half,
                        bounds.right - half, bounds.bottom - radius);
                path.lineTo(bounds.right - half, bounds.top);
                canvas.drawPath(path, paint);
            } else {
                canvas.drawLine(bounds.left + half, bounds.top, bounds.left + half, bounds.bottom, paint);
                canvas.drawLine(bounds.right - half, bounds.top, bounds.right - half, bounds.bottom, paint);
            }
            if (!last) {
                canvas.drawLine(bounds.left + 64 * stroke, bounds.bottom - half,
                        bounds.right - 16 * stroke, bounds.bottom - half, paint);
            }
        }
    }
}
