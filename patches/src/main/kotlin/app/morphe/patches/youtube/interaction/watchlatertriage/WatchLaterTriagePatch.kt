/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.interaction.watchlatertriage

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.misc.settings.preference.InputType
import app.morphe.patches.shared.misc.settings.preference.PreferenceCategory
import app.morphe.patches.shared.misc.settings.preference.PreferenceScreenPreference.Sorting
import app.morphe.patches.shared.misc.settings.preference.SwitchPreference
import app.morphe.patches.shared.misc.settings.preference.TextPreference
import app.morphe.patches.youtube.layout.player.buttons.addPlayerBottomButton
import app.morphe.patches.youtube.layout.player.buttons.playerOverlayButtonsHookPatch
import app.morphe.patches.youtube.misc.extension.sharedExtensionPatch
import app.morphe.patches.youtube.misc.loadvideo.loadVideoHookPatch
import app.morphe.patches.youtube.misc.settings.PreferenceScreen
import app.morphe.patches.youtube.misc.settings.settingsPatch
import app.morphe.patches.youtube.misc.toolbar.hookToolBar
import app.morphe.patches.youtube.misc.toolbar.toolBarHookPatch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.video.information.playerStatusOverrideHook
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.patches.youtube.video.videoid.hookBackgroundPlayVideoId
import app.morphe.patches.youtube.video.videoid.hookVideoId
import app.morphe.patches.youtube.video.videoid.videoIdPatch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

private const val CONTROLLER_CLASS =
    "Lapp/morphe/extension/youtube/patches/watchlatertriage/WatchLaterTriageController;"

private const val TOOLBAR_CLASS =
    "Lapp/morphe/extension/youtube/patches/watchlatertriage/WatchLaterToolbarButton;"

private const val SKIP_BUTTON_CLASS =
    "Lapp/morphe/extension/youtube/videoplayer/WatchLaterSkipButton;"

private const val DELETE_BUTTON_CLASS =
    "Lapp/morphe/extension/youtube/videoplayer/WatchLaterDeleteButton;"

private const val AUDIO_BUTTON_CLASS =
    "Lapp/morphe/extension/youtube/videoplayer/WatchLaterAudioButton;"

private val watchLaterTriageResourcePatch = patch {
    execute {
        copyResources(
            "watchlatertriage",
            ResourceGroup(
                "drawable",
                "morphe_yt_wl_delete.xml",
                "morphe_yt_wl_audio.xml",
                "morphe_yt_wl_triage.xml",
            )
        )
    }
}

@Suppress("unused")
val watchLaterTriagePatch = patch(
    name = "Watch Later triage",
    description = "Adds Watch Later shuffled triage controls synced with a Switchyard server.",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        sharedExtensionPatch,
        addResourcesPatch,
        settingsPatch,
        playerOverlayButtonsHookPatch,
        videoIdPatch,
        videoInformationPatch,
        loadVideoHookPatch,
        toolBarHookPatch,
        watchLaterTriageResourcePatch,
    )

    execute {
        PreferenceScreen.GENERAL.addPreferences(
            PreferenceCategory(
                key = "morphe_wl_triage_category",
                sorting = Sorting.UNSORTED,
                preferences = setOf(
                    SwitchPreference("morphe_wl_triage_enabled", summary = true),
                    TextPreference("morphe_wl_triage_server_url"),
                    TextPreference("morphe_wl_triage_api_token"),
                    TextPreference(
                        "morphe_wl_triage_countdown_sec",
                        inputType = InputType.NUMBER
                    ),
                )
            )
        )

        // Added right-to-left beside Fullscreen: [Skip] [Delete] [Audio] [Fullscreen].
        addPlayerBottomButton(AUDIO_BUTTON_CLASS)
        addPlayerBottomButton(DELETE_BUTTON_CLASS)
        addPlayerBottomButton(SKIP_BUTTON_CLASS)

        hookVideoId("$CONTROLLER_CLASS->onVideoIdChanged(Ljava/lang/String;)V")
        hookBackgroundPlayVideoId("$CONTROLLER_CLASS->onVideoIdChanged(Ljava/lang/String;)V")

        playerStatusOverrideHook(CONTROLLER_CLASS, "onPlayerStatusChanged")

        hookToolBar("$TOOLBAR_CLASS->onToolbarButton")
    }
}
