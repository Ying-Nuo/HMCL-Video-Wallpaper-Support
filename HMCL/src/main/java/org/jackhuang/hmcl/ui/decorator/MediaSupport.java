// SPDX-FileCopyrightText: Copyright (C) 2026 The HMCL Authors
// SPDX-License-Identifier: GPL-3.0-or-later WITH AdditionRef-HMCL
package org.jackhuang.hmcl.ui.decorator;

import org.jetbrains.annotations.NotNullByDefault;

/// Detects whether the JavaFX Media module is available at runtime.
///
/// This class intentionally references no `javafx.scene.media` type so that it stays loadable on
/// platforms where the media module could not be downloaded.
@NotNullByDefault
final class MediaSupport {
    private MediaSupport() {
    }

    /// Checks whether `javafx.scene.media` is present.
    ///
    /// @return `true` when the JavaFX Media module is loadable
    static boolean isAvailable() {
        try {
            Class.forName("javafx.scene.media.MediaView", false, MediaSupport.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }
}
