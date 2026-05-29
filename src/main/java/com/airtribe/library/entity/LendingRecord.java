package com.airtribe.library.entity;

import com.airtribe.library.enums.LendingStatus;

import java.time.LocalDate;
import java.util.UUID;

public class LendingRecord {
    private final String recordId;
    private Book book;
    private Patron patron;
    private LocalDate checkoutDate;
    private LocalDate returnDate;
    private LendingStatus status;

    public LendingRecord(Book book, Patron patron) {
        this.recordId = UUID.randomUUID().toString();
        this.book = book;
        this.patron = patron;
        this.checkoutDate = LocalDate.now();
        this.returnDate = null;
        this.status = LendingStatus.ACTIVE;
    }

    public String getRecordId() {
        return recordId;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public Patron getPatron() {
        return patron;
    }

    public void setPatron(Patron patron) {
        this.patron = patron;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public void setCheckoutDate(LocalDate checkoutDate) {
        this.checkoutDate = checkoutDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public LendingStatus getStatus() {
        return status;
    }

    public void setStatus(LendingStatus status) {
        this.status = status;
    }

    public void markReturned() {
        this.returnDate = LocalDate.now();
        this.status = LendingStatus.RETURNED;
    }

    @Override
    public String toString() {
        return "LendingRecord{" +
                "recordId='" + recordId + '\'' +
                ", book=" + book +
                ", patron=" + patron +
                ", checkoutDate=" + checkoutDate +
                ", returnDate=" + returnDate +
                ", status=" + status +
                '}';
    }
}

