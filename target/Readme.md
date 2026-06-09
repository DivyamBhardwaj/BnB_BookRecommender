# 📚 B&B Book Recommender

A personalized book recommendation system built in Java using
KNN collaborative filtering with cosine similarity, powered by
the GoodBooks-10K dataset.

## 🎯 Features

- KNN collaborative filtering algorithm from scratch
- Cosine similarity for finding similar users
- Weighted rating prediction using neighbor ratings
- Search across 10,000 books by title or author
- Rate any book and get updated recommendations
- REST API built with Spring Boot
- Interactive frontend UI in HTML/CSS/JavaScript

## 🗂️ Project Structure

bookrecommender/
├── src/main/java/com/bookrecommender/
│   ├── Book.java                        # Book data model
│   ├── Ratings.java                     # Ratings data model
│   ├── Recommender.java                 # Core KNN algorithm
│   ├── BookRecommenderController.java   # Spring Boot REST API
│   └── BookrecommenderApplication.java  # Entry point
├── BnB_BookRecommender_FINAL.html       # Frontend UI
├── pom.xml                              # Maven dependencies
└── README.md

## 📊 Dataset

GoodBooks-10K dataset:
- 10,000 books
- 53,424 users
- 5,976,479 ratings

Dataset not included due to size. Download from:
https://github.com/zygmuntz/goodbooks-10k

Place `books.csv` and `ratings.csv` inside a `data/` folder
in the project root.

## ⚙️ How to Run

**1. Clone the repository**

git clone https://github.com/DivyamBhardwaj/BnB_BookRecommender.git

**2. Update the file path**

In `BookRecommenderController.java` update this line to your
local path:
```java
recommender.loadBooks(filepath);
recommender.loadRatings(filepath);
```

**3. Run the server**

Open `BookrecommenderApplication.java` in IntelliJ and click Run.
Wait for:
✅ Data loaded successfully!
Tomcat started on port 8080

**4. Open the frontend**

Double click `BnB_BookRecommender_FINAL.html` in your browser.

## 🔌 API Endpoints

| Endpoint | Description |
|---|---|
| `GET /popular` | Get popular books |
| `GET /search?query=` | Search books by title or author |
| `GET /recommendations?userId=&topN=` | Get KNN recommendations |
| `GET /ratings?userId=` | Get all ratings for a user |
| `GET /predict?userId=&bookId=` | Predict rating for a book |
| `POST /rate?userId=&bookId=&rating=` | Rate a book |

## 🧠 Algorithm

Uses User-Based Collaborative Filtering:

1. For a target user, find K nearest neighbors using cosine similarity
2. Collect books rated by neighbors but not by target user
3. Predict rating = weighted average of neighbor ratings
4. Return top N books sorted by predicted rating

## 🛠️ Tech Stack

- Java 25
- Spring Boot 3.5
- Maven
- HTML / CSS / JavaScript
- GoodBooks-10K Dataset