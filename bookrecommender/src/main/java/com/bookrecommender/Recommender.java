package com.bookrecommender;

import java.io.File;
import java.util.*;
import java.io.FileNotFoundException;



public class Recommender {

    private static class Neighbor {
        int userId;
        double similarity;

        Neighbor(int userId, double similarity) {
            this.userId = userId;
            this.similarity = similarity;
        }
    }
    public static class Recommendation {
        int bookId;
        double predictedRating;

        Recommendation(int bookId, double predictedRating) {
            this.bookId = bookId;
            this.predictedRating = predictedRating;
        }
    }

    // map for userid and rating
    private final Map<Integer, Map<Integer, Double>> userRatings = new HashMap<>();
    // map for bookId andBook
    private final Map<Integer, Book> books = new HashMap<>();

    public void loadBooks(String filePath) throws FileNotFoundException {
        Scanner sc = new Scanner(new File(filePath));
        if (sc.hasNextLine()) sc.nextLine(); // skip header line

        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            // simple CSV split; goodbooks-10k has commas but mostly no quoted commas
            String[] parts = smartSplit(line);

            // need at least: 0=book_id, 7=authors, 9=original_title, 10=title
            if (parts.length < 11) continue;

            try {
                int bookId = Integer.parseInt(parts[0].trim()); // book_id
                String originalTitle = parts[9].trim();
                String title = parts[10].trim();
                if (title.isEmpty()) {
                    title = originalTitle;
                }
                String authors = parts[7].trim(); // authors

                // use authors as the "genres" / secondary info field
                String genres = authors.isEmpty() ? "unknown" : authors;

                books.put(bookId, new Book(bookId, title, genres));
            } catch (NumberFormatException e) {
                // skip bad rows
            }
        }
        sc.close();
    }
    private String[] smartSplit(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                // toggle quote state
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                // end of field
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result.toArray(new String[0]);
    }



    public void loadRatings(String filePath) throws FileNotFoundException {
        Scanner sc = new Scanner(new File(filePath));
        if (sc.hasNextLine()) sc.nextLine(); // skip header

        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            String[] parts = line.split(",", -1);
            if (parts.length < 3) continue;

            try {
                int userId = Integer.parseInt(parts[0].trim()); // user_id
                int bookId = Integer.parseInt(parts[1].trim()); // book_id
                double rating = Double.parseDouble(parts[2].trim());

                userRatings
                        .computeIfAbsent(userId, k -> new HashMap<>())
                        .put(bookId, rating);
            } catch (NumberFormatException e) {
                // skip malformed rows
            }
        }
        sc.close();
    }


    public Map<Integer, Map<Integer, Double>> getUserRatings() {
        return userRatings;
    }

    public Map<Integer, Book> getBooks() {
        return books;
    }

    public double cosineSimilarity(int user1, int user2) {
        Map<Integer, Double> ratings1 = userRatings.get(user1);
        Map<Integer, Double> ratings2 = userRatings.get(user2);

        if (ratings1 == null || ratings2 == null) return 0.0;

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        // Find common books
        Set<Integer> commonBooks = new HashSet<>();
        for (int book : ratings1.keySet()) {
            if (ratings2.containsKey(book)) {
                commonBooks.add(book);
            }
        }

        for (int bookId : commonBooks) {
            double r1 = ratings1.get(bookId);
            double r2 = ratings2.get(bookId);
            dotProduct += r1 * r2;
            norm1 += r1 * r1;
            norm2 += r2 * r2;
        }
//        System.out.println("User " + user1 + " vs " + user2);
//        System.out.println("Common books: " + commonBooks);
//        System.out.println("dot=" + dotProduct + " norm1=" + norm1 + " norm2=" + norm2);


        if (norm1 == 0 || norm2 == 0) return 0.0;
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    // In Recommender class
    private Map<Integer, List<Integer>> neighborCache = new HashMap<>();

    public List<Integer> getKNearestNeighbors(int targetUserId, int k) {
        if (neighborCache.containsKey(targetUserId)) {
            return neighborCache.get(targetUserId);
        }

        PriorityQueue<Neighbor> pq =
                new PriorityQueue<>(Comparator.comparingDouble(n -> n.similarity));

        Map<Integer, Double> targetRatings = userRatings.get(targetUserId);
        if (targetRatings == null || targetRatings.isEmpty()) {
            neighborCache.put(targetUserId, List.of());
            return List.of();
        }

        for (Integer otherUserId : userRatings.keySet()) {
            if (otherUserId.equals(targetUserId)) continue;

            // optional: quick skip if almost no overlap
            double sim = cosineSimilarity(targetUserId, otherUserId);
            if (sim <= 0) continue;

            Neighbor cand = new Neighbor(otherUserId, sim);
            if (pq.size() < k) {
                pq.offer(cand);
            } else if (sim > pq.peek().similarity) {
                pq.poll();
                pq.offer(cand);
            }
        }

        List<Integer> neighbors = new ArrayList<>();
        while (!pq.isEmpty()) {
            neighbors.add(pq.poll().userId);
        }
        Collections.reverse(neighbors); // highest similarity first
        neighborCache.put(targetUserId, neighbors);
        return neighbors;
    }


    // Extract neighbors from heap into list reverse because heap was min
//        List<Integer> neighbors = new ArrayList<>();
//        while (!pq.isEmpty()) {
//            neighbors.add(pq.poll().userId);
//        }
//        Collections.reverse(neighbors); // now descending
//        return neighbors;
//    }
    public double getUserAverageRating(int userId) {
        Map<Integer, Double> ratings = userRatings.get(userId);
        if (ratings == null || ratings.isEmpty()) {
            return 0.0; // or some global average if you want
        }

        double sum = 0.0;
        for (double r : ratings.values()) {
            sum += r;
        }
        return sum / ratings.size();
    }


    public double predictRating(int targetUserId, int bookId) {
        List<Integer> neighbors = getKNearestNeighbors(targetUserId, 5); // k = 5

        double numerator = 0.0;
        double denominator = 0.0;

        for (int neighborId : neighbors) {
            Map<Integer, Double> neighborRatings = userRatings.get(neighborId);
            if (neighborRatings != null && neighborRatings.containsKey(bookId)) {
                double sim = cosineSimilarity(targetUserId, neighborId);
                if (sim == 0.0) continue; // skip useless neighbours

                double neighborRating = neighborRatings.get(bookId);
                numerator += sim * neighborRating;
                denominator += Math.abs(sim);
            }
        }

        if (denominator == 0.0) {
            // fallback: global or user average instead of 0
            return getUserAverageRating(targetUserId); // implement this
        }

        return numerator / denominator;
    }




    public List<Recommendation> getRecommendations(int targetUserId, int topN) {
        Map<Integer, Double> userRatedBooks = userRatings.get(targetUserId);
        if (userRatedBooks == null) return new ArrayList<>();

        List<Integer> neighbors = getKNearestNeighbors(targetUserId, 5);

        // Collect candidate books from neighbors that target hasn't rated
        Set<Integer> candidateBooks = new HashSet<>();
        for (int neighborId : neighbors) {
            Map<Integer, Double> neighborRatings = userRatings.get(neighborId);
            if (neighborRatings != null) {
                for (int bookId : neighborRatings.keySet()) {
                    if (!userRatedBooks.containsKey(bookId)) {
                        candidateBooks.add(bookId);
                    }
                }
            }
        }

        // Predict ratings for candidates only
        List<Recommendation> recommendations = new ArrayList<>();
        for (int bookId : candidateBooks) {
            double predictedRating = predictRating(targetUserId, bookId);
            if (predictedRating > 0) {
                recommendations.add(new Recommendation(bookId, predictedRating));
            }
        }

        // Sort by predicted rating (highest first)
        recommendations.sort((a, b) -> Double.compare(b.predictedRating, a.predictedRating));

        // Return top N
        return recommendations.subList(0, Math.min(topN, recommendations.size()));
    }
    public void addOrUpdateRating(int userId, int bookId, double rating) {
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 0 and 5");
        }
        userRatings
                .computeIfAbsent(userId, k -> new HashMap<>())
                .put(bookId, rating);
    }






}
