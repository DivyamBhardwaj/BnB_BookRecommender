package com.bookrecommender;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@CrossOrigin(origins = "*")
public class BookRecommenderController {

    private Recommender recommender;

    public BookRecommenderController() {
        recommender = new Recommender();
        try {
            recommender.loadBooks("C://Users//Bhardwaj Ji//Downloads//bookrecommender//bookrecommender//data//books.csv/");
            recommender.loadRatings("C://Users//Bhardwaj Ji//Downloads//bookrecommender//bookrecommender//data//ratings.csv/");
            System.out.println("✅ Data loaded successfully!");
        } catch (Exception e) {
            System.out.println("❌ Error loading data: " + e.getMessage());
        }
    }

    // 1. Search books
    @GetMapping("/search")
    public List<Map<String, Object>> searchBooks(@RequestParam String query) {
        List<Map<String, Object>> results = new ArrayList<>();
        String q = query.toLowerCase();
        for (var entry : recommender.getBooks().entrySet()) {
            Book book = entry.getValue();
            if (book.getTitle().toLowerCase().contains(q) ||
                    book.getGenres().toLowerCase().contains(q)) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", book.getId());
                map.put("title", book.getTitle());
                map.put("author", book.getGenres());
                results.add(map);
                if (results.size() >= 20) break;
            }
        }
        return results;
    }

    // 2. Get recommendations
    @GetMapping("/recommendations")
    public List<Map<String, Object>> getRecommendations(
            @RequestParam int userId,
            @RequestParam(defaultValue = "10") int topN) {
        List<Map<String, Object>> results = new ArrayList<>();
        List<Recommender.Recommendation> recs = recommender.getRecommendations(userId, topN);
        for (var rec : recs) {
            Book book = recommender.getBooks().get(rec.bookId);
            if (book != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("bookId", rec.bookId);
                map.put("title", book.getTitle());
                map.put("author", book.getGenres());
                map.put("predictedRating", String.format("%.2f", rec.predictedRating));
                results.add(map);
            }
        }
        return results;
    }

    // 3. Predict rating
    @GetMapping("/predict")
    public Map<String, Object> predictRating(
            @RequestParam int userId,
            @RequestParam int bookId) {
        Map<String, Object> result = new HashMap<>();
        double predicted = recommender.predictRating(userId, bookId);
        Book book = recommender.getBooks().get(bookId);
        result.put("userId", userId);
        result.put("bookId", bookId);
        result.put("title", book != null ? book.getTitle() : "Unknown");
        result.put("predictedRating", String.format("%.2f", predicted));
        return result;
    }

    // 4. Get user ratings
    @GetMapping("/ratings")
    public List<Map<String, Object>> getUserRatings(@RequestParam int userId) {
        List<Map<String, Object>> results = new ArrayList<>();
        var userRatings = recommender.getUserRatings().get(userId);
        if (userRatings == null) return results;
        for (var entry : userRatings.entrySet()) {
            Book book = recommender.getBooks().get(entry.getKey());
            if (book != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("bookId", entry.getKey());
                map.put("title", book.getTitle());
                map.put("author", book.getGenres());
                map.put("rating", entry.getValue());
                results.add(map);
            }
        }
        return results;
    }

    // 5. Rate a book
    @PostMapping("/rate")
    public Map<String, Object> rateBook(
            @RequestParam int userId,
            @RequestParam int bookId,
            @RequestParam double rating) {
        Map<String, Object> result = new HashMap<>();
        try {
            recommender.addOrUpdateRating(userId, bookId, rating);
            Book book = recommender.getBooks().get(bookId);
            result.put("success", true);
            result.put("message", "Rating saved for " + (book != null ? book.getTitle() : bookId));
        } catch (IllegalArgumentException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 6. Popular books (random sample)
    @GetMapping("/popular")
    public List<Map<String, Object>> getPopularBooks() {
        List<Map<String, Object>> results = new ArrayList<>();
        int count = 0;
        for (var entry : recommender.getBooks().entrySet()) {
            Book book = entry.getValue();
            Map<String, Object> map = new HashMap<>();
            map.put("id", book.getId());
            map.put("title", book.getTitle());
            map.put("author", book.getGenres());
            results.add(map);
            if (++count >= 20) break;
        }
        return results;
    }
}