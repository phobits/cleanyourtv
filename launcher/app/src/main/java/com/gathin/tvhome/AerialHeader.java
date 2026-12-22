package com.gathin.tvhome;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextClock;
import android.widget.TextView;

import java.util.Locale;

/**
 * aerial_home's top bar: the buttons in one glass capsule, then a short date and a small clock, all at the right.
 * A button shows its icon; the focused one turns white and opens to show its label. It reuses the header's own
 * views, so the clock format, the redraw after standby and the buttons' actions stay as they are.
 */
final class AerialHeader {
    private static final int BUTTON_DP = 34, PAD_DP = 3, ICON_ROOM_DP = 40;

    private AerialHeader() {
    }

    /** Rebuilds the header and returns the view that holds the date and the clock. */
    static View apply(View root, float density, String clockFormat) {
        Context context = root.getContext();
        View old = root.findViewById(R.id.leftBlock);
        RelativeLayout header = (RelativeLayout) old.getParent();
        LinearLayout buttons = root.findViewById(R.id.topButtons);
        TextClock clock = root.findViewById(R.id.clock), ampm = root.findViewById(R.id.ampm), date = root.findViewById(R.id.date);

        // Screen margins of 40dp for the tiles: a tile sits 8dp inside its cell, the grid has 10dp of its own.
        View column = (View) header.getParent();
        column.setPadding(px(22, density), px(30, density), px(22, density), 0);

        for (View v : new View[]{buttons, clock, ampm, date}) ((ViewGroup) v.getParent()).removeView(v);
        old.setVisibility(View.GONE);

        LinearLayout times = new LinearLayout(context);
        times.setGravity(Gravity.CENTER_VERTICAL);
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        String pattern = DateFormat.getBestDateTimePattern(locale, "EEEdMMM");
        date.setFormat12Hour(pattern);
        date.setFormat24Hour(pattern);
        style(date, 15f, 0xE6FFFFFF, R.string.font_regular);
        style(clock, 19f, 0xFFFFFFFF, R.string.font_medium);
        style(ampm, 13f, 0xE6FFFFFF, R.string.font_medium);
        times.addView(date, wrap(16, density));
        times.addView(clock, wrap(16, density));
        // The gap before AM/PM is part of its pattern, so a 24-hour clock ends on the tiles' right edge.
        ampm.setFormat12Hour("\u2009a");
        times.addView(ampm, wrap(0, density));
        ClockFormat.apply(times, clockFormat);   // again: the patterns above are new

        GradientDrawable capsule = new GradientDrawable();
        capsule.setColor(0x73282C36);
        capsule.setStroke(Math.max(1, px(0.5f, density)), 0x40FFFFFF);
        capsule.setCornerRadius((BUTTON_DP / 2f + PAD_DP) * density);
        buttons.setBackground(capsule);
        int pad = px(PAD_DP, density);
        buttons.setPadding(pad, pad, pad, pad);
        for (int i = 0; i < buttons.getChildCount(); i++) {
            if (buttons.getChildAt(i) instanceof TextView) button((TextView) buttons.getChildAt(i), density);
        }

        LinearLayout bar = new LinearLayout(context);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.addView(buttons, wrap(0, density));
        bar.addView(times, wrap(0, density));
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.addRule(RelativeLayout.ALIGN_PARENT_END);
        lp.setMarginEnd(px(18, density));
        header.addView(bar, lp);
        return times;
    }

    private static void button(TextView button, float density) {
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(0xFFFFFFFF);
        focused.setCornerRadius(BUTTON_DP / 2f * density);
        StateListDrawable background = new StateListDrawable();
        background.addState(new int[]{android.R.attr.state_focused}, focused);
        GradientDrawable active = new GradientDrawable();
        active.setColor(0x596EC1FF);
        active.setCornerRadius(BUTTON_DP / 2f * density);
        background.addState(new int[]{android.R.attr.state_activated}, active);
        button.setBackground(background);
        if (button.getContentDescription() == null) button.setContentDescription(button.getText());
        button.setSingleLine(true);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setMaxWidth(px(200, density));
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) button.getLayoutParams();
        lp.height = px(BUTTON_DP, density);
        lp.setMarginStart(0);
        open(button, button.isFocused(), density);
        button.setOnFocusChangeListener((v, focus) -> open(button, focus, density));
    }

    /** Icon alone, or icon and label while focused. */
    private static void open(TextView button, boolean open, float density) {
        Drawable icon = button.getCompoundDrawablesRelative()[0];
        // The bounds, not the intrinsic size: top_bar_apps logos are drawn smaller than they are.
        int side = Math.max(0, (px(ICON_ROOM_DP, density) - (icon == null ? 0 : icon.getBounds().width())) / 2);
        button.setText(open ? button.getContentDescription() : null);
        button.setCompoundDrawablePadding(open ? px(7, density) : 0);
        button.setPaddingRelative(open ? px(12, density) : side, 0, open ? px(15, density) : side, 0);
        ViewGroup.LayoutParams lp = button.getLayoutParams();
        lp.width = open ? ViewGroup.LayoutParams.WRAP_CONTENT : px(ICON_ROOM_DP, density);
        button.setLayoutParams(lp);
    }

    private static void style(TextView text, float sp, int color, int font) {
        text.setTextSize(sp);
        text.setTextColor(color);
        text.setTypeface(UiFont.get(text.getContext(), font));
        text.setLetterSpacing(-0.01f);
        text.setAllCaps(false);
        text.setIncludeFontPadding(false);
        text.setSingleLine(true);
        text.setLineSpacing(0f, 1f);
    }

    private static LinearLayout.LayoutParams wrap(int marginStartDp, float density) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginStart(px(marginStartDp, density));
        return lp;
    }

    private static int px(float dp, float density) {
        return Math.round(dp * density);
    }
}
