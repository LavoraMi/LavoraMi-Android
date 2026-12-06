package com.andreafilice.lavorami.wrapped;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.andreafilice.lavorami.R;

import java.util.ArrayList;
import java.util.List;

public class WrappedActivity extends AppCompatActivity implements StoryFragment.OnVideoReadyListener {
    private static final int TOTAL_STORIES = 8;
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

        viewPager.setCurrentItem(index, true);
    }
}
