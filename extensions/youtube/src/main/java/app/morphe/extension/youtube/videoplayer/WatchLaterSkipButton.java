/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.videoplayer;

import static app.morphe.extension.shared.StringRef.str;

import android.view.View;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.youtube.patches.LegacyPlayerControlsPatch;
import app.morphe.extension.youtube.patches.watchlatertriage.WatchLaterTriageController;
import app.morphe.extension.youtube.patches.watchlatertriage.WatchLaterTriageState;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Player overlay Skip button showing live remaining Watch Later skips.
 */
@SuppressWarnings("unused")
public final class WatchLaterSkipButton {

    private static WeakReference<TextView> overlayTextRef = new WeakReference<>(null);

    private WatchLaterSkipButton() {
    }

    /**
     * Injection point for {@code playerOverlayButtonsHookPatch}.
     */
    public static void initializeButton(View controlsView) {
        try {
            if (LegacyPlayerControlsPatch.RESTORE_OLD_PLAYER_BUTTONS
                    || !Settings.WATCH_LATER_TRIAGE_ENABLED.get()) {
                return;
            }

            overlayTextRef = new WeakReference<>(PlayerOverlayButton.addButtonWithTextOverlay(
                    controlsView,
                    WatchLaterTriageController::isTriageControlsVisible,
                    v -> WatchLaterTriageController.performSkip(),
                    v -> {
                        WatchLaterTriageController.showQuickMenu();
                        return true;
                    }
            ));
            refresh();
        } catch (Exception ex) {
            Logger.printException(() -> "WatchLaterSkipButton initializeButton failure", ex);
        }
    }

    public static void refresh() {
        TextView view = overlayTextRef.get();
        if (view == null) {
            return;
        }
        WatchLaterTriageState state = WatchLaterTriageController.getState();
        view.setText(state.formatSkipOverlayText());
        view.setContentDescription(str("morphe_wl_triage_skip_desc", Math.max(0, state.getSkipsLeft())));
        view.requestLayout();
        view.invalidate();
        if (view.getParent() instanceof View parent) {
            parent.requestLayout();
            parent.invalidate();
        }
    }
}
