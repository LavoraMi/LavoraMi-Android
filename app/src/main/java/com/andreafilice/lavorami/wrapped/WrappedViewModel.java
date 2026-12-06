package com.andreafilice.lavorami.wrapped;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class WrappedViewModel extends ViewModel {
    private final MutableLiveData<Boolean> muted = new MutableLiveData<>(false);

    public LiveData<Boolean> isMuted() { return muted; }

    public void toggleMuted() {
        muted.setValue(!Boolean.TRUE.equals(muted.getValue()));
    }
}