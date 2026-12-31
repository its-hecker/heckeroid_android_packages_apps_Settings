// SPDX-License-Identifier: Apache-2.0
package com.android.settings.hecker;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;
import com.android.settings.R;

/** Terminal-style presentation matching Heckeroid Lab; native controllers stay in charge. */
public final class HeckerHomepageStyle {
    private static final WeakHashMap<View, RowBackground> ROW_BACKGROUNDS =
            new WeakHashMap<>();

    private static final class RowBackground {
        final boolean selected;
        final float density;
        final int accent;
        final WeakReference<Drawable> drawable;

        RowBackground(boolean selected, float density, int accent, Drawable drawable) {
            this.selected = selected;
            this.density = density;
            this.accent = accent;
            this.drawable = new WeakReference<>(drawable);
        }
    }

    private HeckerHomepageStyle() {}

    public static void bind(PreferenceViewHolder holder, Preference preference) {
        bind(holder, preference, false);
    }

    public static void bind(PreferenceViewHolder holder, Preference preference, boolean selected) {
        if (preference == null || preference instanceof androidx.preference.PreferenceCategory
                || preference instanceof HeckerBrandPreference) return;
        View row = holder.itemView;
        float density = row.getResources().getDisplayMetrics().density;
        int accent = preference.getContext().getColor(R.color.hecker_accent);
        int iconBg = preference.getContext().getColor(R.color.hecker_icon_background);
        int border = preference.getContext().getColor(R.color.hecker_border);
        RowBackground cached = ROW_BACKGROUNDS.get(row);
        if (cached == null || cached.selected != selected || cached.density != density
                || cached.accent != accent || cached.drawable.get() != row.getBackground()) {
            int inset = Math.round(16 * density);
            int rippleColor = (accent & 0x00ffffff) | 0x33000000;
            int highlightColor = (accent & 0x00ffffff) | 0x20000000;
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadius(18 * density);
            GradientDrawable highlight = new GradientDrawable();
            highlight.setColor(highlightColor);
            highlight.setCornerRadius(18 * density);
            Drawable background = new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(rippleColor),
                    selected ? new android.graphics.drawable.InsetDrawable(highlight, inset, 0, inset, 0)
                            : null,
                    new android.graphics.drawable.InsetDrawable(mask, inset, 0, inset, 0));
            row.setBackground(background);
            row.setPaddingRelative(inset * 2, 0, inset * 2, 0);
            ROW_BACKGROUNDS.put(row, new RowBackground(selected, density, accent, background));
        }
        View title = holder.findViewById(android.R.id.title);
        if (title instanceof TextView) {
            TextView label = (TextView) title;
            label.setTextSize(15);
            label.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            label.setTextColor(preference.getContext().getColor(R.color.hecker_home_foreground));
        }
        View summary = holder.findViewById(android.R.id.summary);
        if (summary != null) summary.setVisibility(View.GONE);
        holder.setDividerAllowedAbove(false);
        holder.setDividerAllowedBelow(false);
        View frame = holder.findViewById(R.id.icon_frame);
        ImageView icon = (ImageView) holder.findViewById(android.R.id.icon);
        if (frame == null || icon == null) return;
        // Rounded-square terminal icon badge matching SuiteActivity tiles.
        GradientDrawable square;
        Drawable frameBackground = frame.getBackground();
        if (frameBackground instanceof GradientDrawable
                && ((GradientDrawable) frameBackground).getShape() == GradientDrawable.RECTANGLE) {
            square = (GradientDrawable) frameBackground;
        } else {
            square = new GradientDrawable();
            square.setShape(GradientDrawable.RECTANGLE);
            frame.setBackground(square);
        }
        square.setCornerRadius(12 * density);
        square.setColor(iconBg);
        square.setStroke(Math.max(1, Math.round(density)), border);
        Drawable glyph = preference.getIcon();
        boolean account = preference.getParent() != null
                && "top_level_account_category".equals(preference.getParent().getKey());
        if (account) glyph = preference.getContext().getDrawable(R.drawable.hecker_account);
        if (glyph instanceof AdaptiveIconDrawable) {
            glyph = ((AdaptiveIconDrawable) glyph).getForeground();
        } else if (glyph instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) glyph;
            glyph = layers.getDrawable(layers.getNumberOfLayers() - 1);
        }
        if (glyph != null) {
            Drawable.ConstantState state = glyph.getConstantState();
            if (state != null) glyph = state.newDrawable(preference.getContext().getResources());
            glyph = glyph.mutate();
            glyph.setTint(accent);
            icon.setImageDrawable(glyph);
        }
    }
}
