package com.bookrecommender;

public class Ratings {
    private final int userId;
    private final int bookId;
    private final double rating;

    public Ratings(int userId, int bookId, double rating) {
        this.userId = userId;
        this.bookId = bookId;
        this.rating = rating;
    }

    public int getUserId() {
        return userId;
    }

    public int getBookId() {
        return bookId;
    }

    public double getRating() {
        return rating;
    }
}
