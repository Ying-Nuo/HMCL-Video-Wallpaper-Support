// SPDX-FileCopyrightText: Copyright (C) 2026 The HMCL Authors
// SPDX-License-Identifier: GPL-3.0-or-later WITH AdditionRef-HMCL
package org.jackhuang.hmcl.ui.decorator;

import javafx.beans.value.ChangeListener;
import javafx.geometry.Rectangle2D;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.jackhuang.hmcl.Metadata;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/// Plays a local MP4 video as the launcher wallpaper.
///
/// The video is muted, loops forever and is cropped from its center so that it always covers the
/// whole launcher window, like the CSS `background-size: cover` behavior.
@NotNullByDefault
final class VideoWallpaper {
    private static final Logger LOG = Logger.getLogger(VideoWallpaper.class.getName());

    /// Video containers supported by JavaFX Media on every platform.
    private static final List<String> SUPPORTED_EXTENSIONS = List.of("mp4", "m4v");

    /// Looks for a video wallpaper inside the launcher data directory.
    ///
    /// @return the first existing `.hmcl/background.mp4` or `.hmcl/background.m4v`, or `null` when absent
    static @Nullable Path find() {
        for (String extension : SUPPORTED_EXTENSIONS) {
            Path file = Metadata.HMCL_LOCAL_HOME.resolve("background." + extension);
            if (Files.isRegularFile(file)) {
                return file;
            }
        }
        return null;
    }

    /// Starts a video wallpaper covering `container`.
    ///
    /// @param container the node whose size the video must cover
    /// @return the running wallpaper, or `null` when there is no playable video
    static @Nullable VideoWallpaper play(Region container) {
        Path file = find();
        if (file == null) {
            return null;
        }

        Media media;
        try {
            media = new Media(file.toUri().toString());
        } catch (MediaException | IllegalArgumentException e) {
            LOG.log(Level.WARNING, "Unsupported video wallpaper: " + file, e);
            return null;
        }

        try {
            VideoWallpaper wallpaper = new VideoWallpaper(media, container);
            wallpaper.start();
            return wallpaper;
        } catch (RuntimeException | LinkageError e) {
            LOG.log(Level.WARNING, "Failed to start video wallpaper: " + file, e);
            return null;
        }
    }

    private final MediaPlayer player;
    private final MediaView view;
    private final StackPane layer;
    private final Region container;

    /// Pauses the video while the window is minimized and resumes it afterwards.
    private final ChangeListener<Boolean> iconifiedListener;

    /// Keeps the viewport covering the container after the window is resized.
    private final ChangeListener<Number> sizeListener;

    private @Nullable Stage stage;

    private VideoWallpaper(Media media, Region container) {
        this.player = new MediaPlayer(media);
        this.view = new MediaView(player);
        this.layer = new StackPane(view);
        this.container = container;
        this.iconifiedListener = (observable, oldValue, iconified) -> {
            if (iconified) {
                player.pause();
            } else {
                player.play();
            }
        };
        this.sizeListener = (observable, oldValue, newValue) -> updateViewport();
    }

    /// The node that renders the video.
    Region node() {
        return layer;
    }

    private void start() {
        layer.setMouseTransparent(true);
        view.setMouseTransparent(true);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.fitWidthProperty().bind(container.widthProperty());
        view.fitHeightProperty().bind(container.heightProperty());

        player.setCycleCount(MediaPlayer.INDEFINITE);
        player.setMute(true);
        player.setAutoPlay(true);
        player.setOnError(() -> LOG.log(Level.WARNING, "Video wallpaper playback failed", player.getError()));

        // The natural size is only known once the media is ready.
        player.getMedia().widthProperty().addListener(sizeListener);
        player.getMedia().heightProperty().addListener(sizeListener);
        player.statusProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == MediaPlayer.Status.READY) {
                updateViewport();
            }
        });

        container.widthProperty().addListener(sizeListener);
        container.heightProperty().addListener(sizeListener);

        layer.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene == null) {
                dispose();
                return;
            }

            Window window = newScene.getWindow();
            if (window instanceof Stage newStage) {
                stage = newStage;
                newStage.iconifiedProperty().addListener(iconifiedListener);
            }
        });

        updateViewport();
    }

    /// Crops the video from its center so that it fills the container without distortion.
    private void updateViewport() {
        double targetWidth = container.getWidth();
        double targetHeight = container.getHeight();
        double videoWidth = player.getMedia().getWidth();
        double videoHeight = player.getMedia().getHeight();

        if (targetWidth <= 0.0 || targetHeight <= 0.0 || videoWidth <= 0.0 || videoHeight <= 0.0) {
            view.setViewport(null);
            return;
        }

        double scale = Math.max(targetWidth / videoWidth, targetHeight / videoHeight);
        double width = Math.min(videoWidth, targetWidth / scale);
        double height = Math.min(videoHeight, targetHeight / scale);
        view.setViewport(new Rectangle2D(
                (videoWidth - width) / 2.0,
                (videoHeight - height) / 2.0,
                width,
                height));
    }

    /// Stops playback and releases the media player.
    void dispose() {
        if (stage != null) {
            stage.iconifiedProperty().removeListener(iconifiedListener);
            stage = null;
        }
        view.fitWidthProperty().unbind();
        view.fitHeightProperty().unbind();
        view.setMediaPlayer(null);
        player.stop();
        player.dispose();
    }
}
