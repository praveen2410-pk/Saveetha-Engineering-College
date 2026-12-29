package com.saveetha.p2p;

import android.view.View;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.graphics.Color;

public final class InsetsHelper {

    private InsetsHelper() {
    }

    public static void enableEdgeToEdgeLightBars(ComponentActivity activity) {
        EdgeToEdge.enable(
                activity,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        );
    }

    public static void enableEdgeToEdgeDarkStatusBar(ComponentActivity activity) {
        EdgeToEdge.enable(
                activity,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        );
    }

    public static void applySystemBarInsets(View target, boolean includeIme) {
        if (target == null) return;
        final int initialLeft = target.getPaddingLeft();
        final int initialTop = target.getPaddingTop();
        final int initialRight = target.getPaddingRight();
        final int initialBottom = target.getPaddingBottom();

        final int mask = WindowInsetsCompat.Type.systemBars()
                | WindowInsetsCompat.Type.displayCutout()
                | (includeIme ? WindowInsetsCompat.Type.ime() : 0);

        ViewCompat.setOnApplyWindowInsetsListener(target, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(mask);
            v.setPadding(
                    initialLeft + insets.left,
                    initialTop + insets.top,
                    initialRight + insets.right,
                    initialBottom + insets.bottom
            );
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(target);
    }

    public static void applyTopBarAndContentInsets(View topBar, View content, boolean includeIme) {
        if (topBar != null) {
            final int topInitialLeft = topBar.getPaddingLeft();
            final int topInitialTop = topBar.getPaddingTop();
            final int topInitialRight = topBar.getPaddingRight();
            final int topInitialBottom = topBar.getPaddingBottom();

            ViewCompat.setOnApplyWindowInsetsListener(topBar, (v, windowInsets) -> {
                Insets insets = windowInsets.getInsets(
                        WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                );
                v.setPadding(
                        topInitialLeft + insets.left,
                        topInitialTop + insets.top,
                        topInitialRight + insets.right,
                        topInitialBottom
                );
                return windowInsets;
            });
            ViewCompat.requestApplyInsets(topBar);
        }

        if (content != null) {
            final int cInitialLeft = content.getPaddingLeft();
            final int cInitialTop = content.getPaddingTop();
            final int cInitialRight = content.getPaddingRight();
            final int cInitialBottom = content.getPaddingBottom();

            final int mask = WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | (includeIme ? WindowInsetsCompat.Type.ime() : 0);

            ViewCompat.setOnApplyWindowInsetsListener(content, (v, windowInsets) -> {
                Insets insets = windowInsets.getInsets(mask);
                v.setPadding(
                        cInitialLeft + insets.left,
                        cInitialTop,
                        cInitialRight + insets.right,
                        cInitialBottom + insets.bottom
                );
                return windowInsets;
            });
            ViewCompat.requestApplyInsets(content);
        }
    }

    public static void applyMarginInsets(View target, boolean includeIme) {
        if (target == null || !(target.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams)) {
            return;
        }
        android.view.ViewGroup.MarginLayoutParams initialParams =
                (android.view.ViewGroup.MarginLayoutParams) target.getLayoutParams();
        final int initialRight = initialParams.rightMargin;
        final int initialBottom = initialParams.bottomMargin;
        final int mask = WindowInsetsCompat.Type.systemBars()
                | WindowInsetsCompat.Type.displayCutout()
                | (includeIme ? WindowInsetsCompat.Type.ime() : 0);

        ViewCompat.setOnApplyWindowInsetsListener(target, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(mask);
            android.view.ViewGroup.MarginLayoutParams lp =
                    (android.view.ViewGroup.MarginLayoutParams) v.getLayoutParams();
            lp.rightMargin = initialRight + insets.right;
            lp.bottomMargin = initialBottom + insets.bottom;
            v.setLayoutParams(lp);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(target);
    }
}
