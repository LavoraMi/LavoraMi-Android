package com.andreafilice.lavorami.wrapped;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.lifecycle.ViewModelProvider;

import com.andreafilice.lavorami.R;

public class StoryFragment extends Fragment {
    private static final String ARG_VIDEO_RES = "video_res";
    private static final String ARG_LOOPS = "loops";

    private ExoPlayer player;
    private PlayerView playerView;

    private final Handler progressHandler = new Handler(Looper.getMainLooper());
    private final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            if (player != null && listener != null && isResumed()) {
                long duration = player.getDuration();
                long position = player.getCurrentPosition();

                if (duration > 0) {
                    long clampedPos = Math.min(Math.max(0L, position), duration);
                    listener.onVideoProgress(clampedPos, duration);
                }

                if (player.isPlaying() || player.getPlaybackState() == Player.STATE_BUFFERING)
                    progressHandler.postDelayed(this, 50L);
            }
        }
    };

    public interface OnVideoReadyListener {
        void onVideoProgress(long positionMs, long durationMs);
        void onVideoCompleted();
    }

    private OnVideoReadyListener listener;

    public static StoryFragment newInstance(int videoResId, boolean loops) {
        StoryFragment fragment = new StoryFragment();
        Bundle args = new Bundle();

        args.putInt(ARG_VIDEO_RES, videoResId);
        args.putBoolean(ARG_LOOPS, loops);
        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnVideoReadyListener) {
            listener = (OnVideoReadyListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_story, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        playerView = view.findViewById(R.id.playerView);
        player = new ExoPlayer.Builder(requireContext()).build();
        playerView.setPlayer(player);

        boolean loops = getArguments() != null && getArguments().getBoolean(ARG_LOOPS, false);
        player.setRepeatMode(loops ? Player.REPEAT_MODE_ONE : Player.REPEAT_MODE_OFF);

        WrappedViewModel viewModel = new ViewModelProvider(requireActivity()).get(WrappedViewModel.class);
        viewModel.isMuted().observe(getViewLifecycleOwner(), muted -> {
            if (player != null) player.setVolume(muted ? 0f : 1f);
        });

        int videoResId = getArguments() != null ? getArguments().getInt(ARG_VIDEO_RES) : 0;
        Uri videoUri = Uri.parse("android.resource://" + requireContext().getPackageName() + "/" + videoResId);

        MediaItem mediaItem = MediaItem.fromUri(videoUri);
        player.setMediaItem(mediaItem);
        player.prepare();

        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_READY && isResumed()) {
                    startProgressUpdates();
                }
                else if (state == Player.STATE_ENDED && isResumed()) {
                    stopProgressUpdates();
                    
                    if (listener != null) {
                        listener.onVideoCompleted();
                    }
                }
            }

            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                if (isPlaying && isResumed()) {
                    startProgressUpdates();
                }
            }
        });
    }

    private void startProgressUpdates() {
        progressHandler.removeCallbacks(progressRunnable);
        progressHandler.post(progressRunnable);
    }

    private void stopProgressUpdates() {
        progressHandler.removeCallbacks(progressRunnable);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (player == null) return;

        player.seekTo(0);
        player.setPlayWhenReady(true);
        startProgressUpdates();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopProgressUpdates();
        if (player != null) {
            player.pause();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopProgressUpdates();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}