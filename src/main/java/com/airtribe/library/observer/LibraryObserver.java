package com.airtribe.library.observer;

public interface LibraryObserver {
    void onEvent(LibraryEvent event, Object payload);
}

