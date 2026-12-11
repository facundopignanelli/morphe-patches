/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.videoplayer;

import static app.morphe.extension.shared.StringRef.str;

import android.view.View;
import android.widget.ImageView;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.youtube.patches.LegacyPlayerControlsPatch;
import app.morphe.extension.youtube.patches.watchlatertriage.WatchLaterTriageController;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Player overlay Save as Audio button (adds video to Audio Listen Later and removes from Watch Later).
 */
@SuppressWarnings("unused")
public final class WatchLaterAudioButton {

    private static WeakReference<ImageView> overlayButtonRef = new WeakReference<>(null);

    private WatchLaterAudioButton() {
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

            overlayButtonRef = new WeakReference<>(PlayerOverlayButton.addButton(
                    controlsView,
                    "morphe_yt_wl_audio",
                    WatchLaterTriageController::isTriageControlsVisible,
                    v -> WatchLaterTriageController.performSaveAudio(),
                    v -> {
                        WatchLaterTriageController.showQuickMenu();
                        return true;
                    }
            ));
            refresh();
        } catch (Exception ex) {
            Logger.printException(() -> "WatchLaterAudioButton initializeButton failure", ex);
        }
    }

    public static void refresh() {
        ImageView view = overlayButtonRef.get();
        if (view == null) {
            return;
        }
        view.setContentDescription(str("morphe_wl_triage_audio_desc"));
        view.requestLayout();
        view.invalidate();
        if (view.getParent() instanceof View parent) {
            parent.requestLayout();
            parent.invalidate();
        }
    }
}
