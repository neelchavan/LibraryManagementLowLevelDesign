package com.airtribe.library.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NotificationObserver implements LibraryObserver {
    private static final Logger logger = LoggerFactory.getLogger(NotificationObserver.class);

    @Override
    public void onEvent(LibraryEvent event, Object payload) {
        switch (event) {
            case BOOK_CHECKED_OUT:
                logger.info("Notification: Book has been checked out. Payload: {}", payload);
                break;
            case BOOK_RETURNED:
                logger.info("Notification: Book has been returned. Payload: {}", payload);
                break;
            case BOOK_RESERVED:
                logger.info("Notification: Book has been reserved. Payload: {}", payload);
                break;
            case BOOK_AVAILABLE:
                logger.info("Notification: Book is now available. Payload: {}", payload);
                break;
            default:
                logger.warn("Unknown event type: {}", event);
        }
    }
}

