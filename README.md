# Way2News Clone – Personalized News Aggregation Platform

Java Full-Stack personalized news aggregation platform built with **Java 17/21**, **Spring Boot 3.3**, **MongoDB**, and **JSP + HTML5 + CSS3 + JavaScript** on port **8090**.

## Features

- **Automatic Real-Time News Updates:** Fetches live news across all categories and registered user local areas automatically with zero manual admin intervention.
- **9 News Categories:** Politics, Sports, Technology, Entertainment, Local, Education, Health & Wellness, Finance, and Business.
- **Multi-Language Support:** Top-right language dropdown and user language preferences supporting English, Telugu, Hindi, Tamil, Kannada, Malayalam, and Marathi.
- **Local Area Personalization:** Users enter their local area/city during registration (and can update it in preferences) to receive area-specific Local news.
- **Rule-Based Personalized Feed:** Ranks stories using category preferences, reading history, and recency (`FeedService` + `FeedRanker`).
- **Bookmarks / Save for Later:** Users can bookmark any article card or popup modal and view saved stories under **Saved** (`/bookmarks`).
- **Reading History & Admin Moderation:** Tracks read articles for users and provides an admin panel (`/admin/dashboard`, `/admin/articles`) for content CRUD and analytics.
- **All-Device & Cross-Browser Responsive Design:** Media queries and vendor fallbacks adapt layouts cleanly across desktop, tablet, and mobile viewports.

## Run Locally (Without Docker)

1. Ensure local **MongoDB Community Server** (`mongod`) is running on `localhost:27017` (or set `MONGODB_URI` to a MongoDB Atlas connection string).
2. Start the server:
   ```bash
   mvn spring-boot:run
   ```
3. Open **http://localhost:8090**.
