package com.bookrecommender;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main{
    public static void main(){
        Scanner scanner = new Scanner(System.in);
        Recommender recommender = new Recommender();

        try {
            System.out.println("🔥 Loading Book Recommender...");
            recommender.loadBooks("C://Users//Bhardwaj Ji//Downloads//bookrecommender//bookrecommender//data//books.csv/");
            recommender.loadRatings("C://Users//Bhardwaj Ji//Downloads//bookrecommender//bookrecommender//data//ratings.csv/");
            System.out.println("✅ Loaded " + recommender.getUserRatings().size() + " users, " +
                    recommender.getBooks().size() + " books\n");
        } catch (FileNotFoundException e) {
            System.err.println("❌ Error: Create data/ folder with ratings.csv and books.csv");
            return;
        }

        while (true) {
            showMenu();
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1: showUserRatings(scanner, recommender); break;
                case 2: getRecommendations(scanner, recommender); break;
                case 3: searchBooks(scanner, recommender); break;
                case 4: predictSingleRating(scanner, recommender); break;
                case 5: rateBook(scanner, recommender); break;
                case 6: System.out.println("👋 Thanks for using Book Recommender!"); return;
                default: System.out.println("❌ Invalid option. Try 1-6.");
            }
            System.out.println();
        }
    }

    private static void showMenu() {
        System.out.println("\n📚 === BOOK RECOMMENDER ===");
        System.out.println("1. 📖 Show my ratings");
        System.out.println("2. 🎯 Get recommendations");
        System.out.println("3. 🔍 Search books by name/genre");
        System.out.println("4. 🔮 Predict rating for a book");
        System.out.println("5. ⭐ Rate a book");
        System.out.println("6. 🚪 Exit");
        System.out.print("Choose (1-6): ");
    }

    private static void showUserRatings(Scanner scanner, Recommender recommender) {
        System.out.print("Enter user ID: ");
        int userId = scanner.nextInt();

        var userRatings = recommender.getUserRatings().get(userId);
        if (userRatings == null) {
            System.out.println("❌ User " + userId + " not found!");
            return;
        }

        System.out.println("\n📖 User " + userId + "'s ratings:");
        for (var entry : userRatings.entrySet()) {
            int bookId = entry.getKey();
            double rating = entry.getValue();
            var book = recommender.getBooks().get(bookId);
            if (book != null) {
                System.out.println("  " + book.getId() + ". " + book.getTitle() + ": " + rating + "⭐");
            }
        }
    }

    private static void getRecommendations(Scanner scanner, Recommender recommender) {
        System.out.print("Enter user ID: ");
        int userId = scanner.nextInt();
        System.out.print("How many recommendations? ");
        int topN = scanner.nextInt();

        List<Recommender.Recommendation> recs = recommender.getRecommendations(userId, topN);
        if (recs.isEmpty()) {
            System.out.println("❌ No recommendations found for user " + userId);
            return;
        }

        System.out.println("\n🎯 Top " + topN + " recommendations for User " + userId + ":");
        for (int i = 0; i < recs.size(); i++) {
            var rec = recs.get(i);
            var book = recommender.getBooks().get(rec.bookId);
            if (book != null) {
                System.out.println((i+1) + ". " + book.getTitle() +
                        " (" + book.getGenres() + "): " + String.format("%.2f", rec.predictedRating) + "⭐");
            }
        }
    }

    private static void searchBooks(Scanner scanner, Recommender recommender) {
        System.out.print("🔍 Enter book name or genre (e.g. 'Harry Potter' or 'fantasy'): ");
        //scanner.nextLine();
        String query = scanner.nextLine().toLowerCase();

        List<Integer> matchingBooks = new ArrayList<>();
        for (var entry : recommender.getBooks().entrySet()) {
            int bookId = entry.getKey();
            Book book = entry.getValue();
            if (book.getTitle().toLowerCase().contains(query)){
                matchingBooks.add(bookId);
            }
        }
        for (var entry : recommender.getBooks().entrySet()) {
            int bookId = entry.getKey();
            Book book = entry.getValue();
            if (book.getGenres().toLowerCase().contains(query)){
                matchingBooks.add(bookId);
            }
        }


        if (matchingBooks.isEmpty()) {
            System.out.println("❌ No books found matching '" + query + "'");
            return;
        }

        System.out.println("\n📚 Found " + Math.min(10,matchingBooks.size()) + " matching books:");
        for (int i = 0; i < Math.min(10, matchingBooks.size()); i++) {
            Book book = recommender.getBooks().get(matchingBooks.get(i));
            System.out.println((i+1) + ". " + book.getId() + " - " + book.getTitle() +
                    " (" + book.getGenres() + ")");
        }
    }

    private static void predictSingleRating(Scanner scanner, Recommender recommender) {
        System.out.println("🔍 First, use option 3 to search for book ID");
        searchBooks(scanner, recommender);

        System.out.print("Enter user ID: ");
        int userId = scanner.nextInt();
        System.out.print("Enter book ID from search results: ");
        int bookId = scanner.nextInt();

        double predicted = recommender.predictRating(userId, bookId);
        Book book = recommender.getBooks().get(bookId);
        if (book != null) {
            System.out.println("\n🔮 Predicted rating for '" + book.getTitle() + "': " +
                    String.format("%.2f", predicted) + "⭐");
        } else {
            System.out.println("❌ Book " + bookId + " not found!");
        }
    }

    // ⭐ NEW: Rate a book (uses search)
    private static void rateBook(Scanner scanner, Recommender recommender) {
        System.out.println("🔍 Search for book to rate:");
        System.out.print("Enter book name or genre: ");
        //scanner.nextLine(); // consume leftover newline
        String query = scanner.nextLine().toLowerCase();

        // Find matching books
        List<Integer> matchingBooks = new ArrayList<>();
        for (var entry : recommender.getBooks().entrySet()) {
            int bookId = entry.getKey();
            Book book = entry.getValue();
            if (book.getTitle().toLowerCase().contains(query) ||
                    book.getGenres().toLowerCase().contains(query)) {
                matchingBooks.add(bookId);
            }
        }

        if (matchingBooks.isEmpty()) {
            System.out.println("❌ No books found matching '" + query + "'");
            return;
        }

        System.out.println("\n📚 Found " + matchingBooks.size() + " matching books:");
        int limit = Math.min(10, matchingBooks.size());
        for (int i = 0; i < limit; i++) {
            int bookId = matchingBooks.get(i);
            Book book = recommender.getBooks().get(bookId);
            System.out.println((i + 1) + ". " + book.getId() + " - " + book.getTitle() +
                    " (" + book.getGenres() + ")");
        }

        System.out.print("\nEnter book number (1-" + limit + "): ");
        int choice = scanner.nextInt();
        if (choice < 1 || choice > limit) {
            System.out.println("❌ Invalid choice!");
            return;
        }
        int selectedBookId = matchingBooks.get(choice - 1);
        Book selectedBook = recommender.getBooks().get(selectedBookId);

        System.out.print("Enter your user ID (new ID will create a new user): ");
        int userId = scanner.nextInt();

        System.out.print("Rate '" + selectedBook.getTitle() + "' (0-5): ");
        double rating = scanner.nextDouble();

        try {
            recommender.addOrUpdateRating(userId, selectedBookId, rating);
            System.out.println("✅ Rating saved! '" + selectedBook.getTitle() + "': " + rating + "⭐");

            System.out.print("See updated recommendations for this user? (y/n): ");
            scanner.nextLine(); // consume newline
            String ans = scanner.nextLine().trim().toLowerCase();
            if (ans.startsWith("y")) {
                System.out.print("How many recommendations? ");
                int topN = scanner.nextInt();
                List<Recommender.Recommendation> recs = recommender.getRecommendations(userId, topN);
                if (recs.isEmpty()) {
                    System.out.println("ℹ️ No recommendations yet for user " + userId);
                } else {
                    System.out.println("\n🎯 Updated recommendations for User " + userId + ":");
                    for (int i = 0; i < recs.size(); i++) {
                        var rec = recs.get(i);
                        var book = recommender.getBooks().get(rec.bookId);
                        if (book != null) {
                            System.out.println((i + 1) + ". " + book.getTitle() +
                                    " (" + book.getGenres() + "): " +
                                    String.format("%.2f", rec.predictedRating) + "⭐");
                        }
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("❌ " + e.getMessage());
        }

    }
}
