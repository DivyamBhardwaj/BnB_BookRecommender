package com.bookrecommender;

public class Book {
    private final int id;
    private final String title;
    private final String genres;

    public Book(int id, String title, String genres) {
        this.id = id;
        this.title = title;
        this.genres = genres;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenres() {
        return genres;
    }

    @Override
    public String toString() {
        return title + " (" + genres + ")";
    }
}

