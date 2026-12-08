package com.andreafilice.lavorami.wrapped;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.andreafilice.lavorami.R;

import java.util.ArrayList;
import java.util.List;

public class WrappedActivity extends AppCompatActivity implements StoryFragment.OnVideoReadyListener {
    private static final int TOTAL_STORIES = 8;
    private static final long END_BUTTONS_DELAY_MS = 5000;

    private WrappedViewModel viewModel;
    private ImageButton btnMute;
    private View endButtons;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable showEndButtons = () -> {
        endButtons.setAlpha(0f);
        endButtons.setVisibility(View.VISIBLE);
        endButtons.animate().alpha(1f).setDuration(600).start();
    };

    private ViewPager2 viewPager;
    private LinearLayout progressContainer;
    private final List<View> progressFills = new ArrayList<>();
    private int currentIndex = 0;
    private boolean isFirstPageSelection = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wrapped);

        viewPager = findViewById(R.id.storiesViewPager);
        progressContainer = findViewById(R.id.progressContainer);

        viewModel = new ViewModelProvider(this).get(WrappedViewModel.class);
        btnMute = findViewById(R.id.btnMute);
        endButtons = findViewById(R.id.endButtons);

        setupButtons();
        setupViewPager();
        setupProgressBars();
        setupTapZones();

        startStoryForPosition(currentIndex);
    }

    private void setupViewPager() {
        StoriesPagerAdapter adapter = new StoriesPagerAdapter(this, TOTAL_STORIES);
        viewPager.setAdapter(adapter);
        viewPager.setUserInputEnabled(true);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);

                if (isFirstPageSelection) {
                    isFirstPageSelection = false;
                    if (position == currentIndex) return;
                }

                onStoryChanged(position);
            }
        });
    }

    private void setupProgressBars() {
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < TOTAL_STORIES; i++) {
            View segment = inflater.inflate(R.layout.item_stories_progress_bar, progressContainer, false);
            progressContainer.addView(segment);
            progressFills.add(segment.findViewById(R.id.progressFill));
        }
    }

    private void setupTapZones() {
        findViewById(R.id.tapPrevious).setOnClickListener(v -> goToStory(currentIndex - 1));
        findViewById(R.id.tapNext).setOnClickListener(v -> goToStory(currentIndex + 1));
    }

    private void onStoryChanged(int position) {
        boolean movingForward = position > currentIndex;

        for (int i = 0; i < position; i++) {
            setFillWidthInstant(progressFills.get(i), 1f);
        }
        for (int j = position + 1; j < TOTAL_STORIES; j++) {
            setFillWidthInstant(progressFills.get(j), 0f);
        }

        if (currentIndex >= 0 && currentIndex < TOTAL_STORIES && currentIndex != position) {
            setFillWidthInstant(progressFills.get(currentIndex), movingForward ? 1f : 0f);
        }

        currentIndex = position;
        startStoryForPosition(position);
        scheduleEndButtons(position);
    }

    private void startStoryForPosition(int position) {
        setFillWidthInstant(progressFills.get(position), 0f);
    }

    @Override
    public void onVideoProgress(long positionMs, long durationMs) {
        if (durationMs > 0 && currentIndex >= 0 && currentIndex < TOTAL_STORIES) {
            float fraction = (float) positionMs / (float) durationMs;
            fraction = Math.min(1f, Math.max(0f, fraction));
            setFillWidthDirect(progressFills.get(currentIndex), fraction);
        }
    }

    @Override
    public void onVideoCompleted() {
        goToStory(currentIndex + 1);
    }

    private void setFillWidthInstant(View fill, float fraction) {
        View parent = (View) fill.getParent();

        if (parent.getWidth() > 0) applyFillWidth(fill, parent.getWidth(), fraction);
        else {
            parent.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    parent.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    applyFillWidth(fill, parent.getWidth(), fraction);
                }
            });
        }
    }

    private void setFillWidthDirect(View fill, float fraction) {
        View parent = (View) fill.getParent();
        int totalWidth = parent.getWidth();
        if (totalWidth > 0) applyFillWidth(fill, totalWidth, fraction);
    }

    private void applyFillWidth(View fill, int totalWidth, float fraction) {
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) fill.getLayoutParams();
        params.width = (int) (totalWidth * fraction);
        fill.setLayoutParams(params);
    }

    private void goToStory(int index) {
        if (index < 0) return;

        if (index >= TOTAL_STORIES) {
            finish();
            return;
        }

        viewPager.setCurrentItem(index, false);
    }

    private void setupButtons() {
        btnMute.setOnClickListener(v -> viewModel.toggleMuted());
        viewModel.isMuted().observe(this, muted -> btnMute.setImageResource(muted ? R.drawable.ic_volume_off : R.drawable.ic_volume_up));

        findViewById(R.id.btnClose).setOnClickListener(v -> finish());
        findViewById(R.id.btnCloseEnd).setOnClickListener(v -> finish());
        findViewById(R.id.btnShare).setOnClickListener(v -> shareImage());
    }

    private void scheduleEndButtons(int position) {
        handler.removeCallbacks(showEndButtons);
        endButtons.animate().cancel();
        endButtons.setAlpha(0f);
        endButtons.setVisibility(View.INVISIBLE);

        if (position == TOTAL_STORIES - 1) handler.postDelayed(showEndButtons, END_BUTTONS_DELAY_MS);
    }

    private void shareImage() {
        try {
            File dir = new File(getCacheDir(), "shared");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "Share_Image.png");

            try (InputStream in = getResources().openRawResource(R.raw.share_image);
                 FileOutputStream out = new FileOutputStream(file)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
            }

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.setClipData(ClipData.newRawUri("", uri));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(intent, "Condividi"));
        }
        catch (IOException e) {
            Toast.makeText(this, getString(R.string.unknownErrorToast), Toast.LENGTH_SHORT).show();
        }
    }
}
