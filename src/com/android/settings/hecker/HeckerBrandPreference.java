// SPDX-License-Identifier: Apache-2.0
package com.android.settings.hecker;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;
import com.android.settings.R;

/** Terminal-style branding cards around the native Settings pages. Device summaries remain controller-owned. */
public final class HeckerBrandPreference extends Preference {
    private final boolean maintainer, display;
    private final CharSequence brandedTitle;
    private final CharSequence promptCmd;
    private final String windowPath;

    public HeckerBrandPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        maintainer = "hecker_maintainer".equals(getKey());
        display = "hecker_display_header".equals(getKey());
        if (!maintainer && !display) {
            SpannableString label = new SpannableString("> Heckeroid OS");
            label.setSpan(new ForegroundColorSpan(context.getColor(R.color.hecker_accent)),
                    0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            brandedTitle = label;
            promptCmd = prompt(context, "./heckeroid --settings");
            windowPath = "heckeroid@" + Build.DEVICE + ":~/settings";
        } else if (display) {
            brandedTitle = null;
            promptCmd = prompt(context, "./display --tune");
            windowPath = "heckeroid@" + Build.DEVICE + ":~/display";
        } else {
            brandedTitle = null;
            promptCmd = null;
            windowPath = null;
        }
        setLayoutResource(maintainer ? R.layout.hecker_maintainer_preference : R.layout.hecker_brand_preference);
        setSelectable(!display);
        setOnPreferenceClickListener(preference -> {
            if (maintainer) suite(true);
            else if (!display) context.startActivity(new Intent(android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS));
            return true;
        });
    }

    private static CharSequence prompt(Context context, String command) {
        SpannableString line = new SpannableString("$ " + command);
        line.setSpan(new ForegroundColorSpan(context.getColor(R.color.hecker_prompt)),
                0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return line;
    }

    private static void dot(View view, int color) {
        if (view == null) return;
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(color);
        view.setBackground(shape);
    }

    private void suite(boolean about) {
        Intent intent = new Intent().setClassName("com.android.settings",
                about ? "org.hecker.suite.SupportActivity" : "org.hecker.suite.SuiteActivity");
        try { getContext().startActivity(intent); }
        catch (android.content.ActivityNotFoundException unavailable) {
            android.widget.Toast.makeText(getContext(), R.string.hecker_suite_unavailable, android.widget.Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        holder.setDividerAllowedAbove(false);
        holder.setDividerAllowedBelow(false);
        holder.itemView.setClipToOutline(true);
        if (maintainer) {
            View button = holder.findViewById(R.id.hecker_suite_button);
            if (button instanceof TextView) {
                SpannableString text = new SpannableString("> " + getContext().getString(R.string.hecker_suite_name));
                text.setSpan(new ForegroundColorSpan(getContext().getColor(R.color.hecker_accent)),
                        0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ((TextView) button).setText(text);
            }
            button.setOnClickListener(v -> suite(false));
            return;
        }
        dot(holder.findViewById(R.id.hecker_dot_red), 0xffff5f57);
        dot(holder.findViewById(R.id.hecker_dot_yellow), 0xffffbd2e);
        dot(holder.findViewById(R.id.hecker_dot_green), 0xff28c840);
        TextView path = (TextView) holder.findViewById(R.id.hecker_terminal_path);
        if (path != null && windowPath != null) path.setText(windowPath);
        TextView cmd = (TextView) holder.findViewById(R.id.hecker_terminal_cmd);
        if (cmd != null && promptCmd != null) cmd.setText(promptCmd);
        TextView title = (TextView) holder.findViewById(android.R.id.title);
        TextView summary = (TextView) holder.findViewById(android.R.id.summary);
        title.setVisibility(View.VISIBLE);
        summary.setVisibility(View.VISIBLE);
        ImageView art = (ImageView) holder.findViewById(R.id.hecker_hero_art);
        if (display) {
            title.setText(R.string.hecker_display_hero_title);
            title.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            summary.setText(R.string.hecker_display_hero_summary);
            art.setImageResource(R.drawable.hecker_phone_art);
            holder.findViewById(R.id.hecker_android_chip).setVisibility(View.GONE);
        } else {
            title.setText(brandedTitle);
            title.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            summary.setText(R.string.hecker_brand_tagline);
            art.setImageResource(R.drawable.hecker_mascot);
        }
    }
}
