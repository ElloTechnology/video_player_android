// Copyright 2013 The Flutter Authors
// Use of this source code is governed by a BSD-style license that can be
// found in the LICENSE file.

package io.flutter.plugins.videoplayer;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class VideoPlayerOptions {
  public boolean mixWithOthers;

  /**
   * The duration of the back buffer in milliseconds, used to configure ExoPlayer's load control.
   */
  @Nullable public Long backBufferDurationMs;

  /**
   * Whether playback describes itself as voice communication rather than media.
   *
   * <p>Communication attributes route audio to the telephony stream, so playback shares the volume
   * of an in-progress voice call instead of using a media stream the user cannot adjust while that
   * call holds the device's audio mode.
   */
  public boolean useCommunicationAudioAttributes;

  public VideoPlayerOptions() {}

  /** Copy constructor to ensure all options are reliably copied. */
  public VideoPlayerOptions(@NonNull VideoPlayerOptions other) {
    this.mixWithOthers = other.mixWithOthers;
    this.backBufferDurationMs = other.backBufferDurationMs;
    this.useCommunicationAudioAttributes = other.useCommunicationAudioAttributes;
  }
}
