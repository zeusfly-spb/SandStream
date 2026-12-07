# Sand Stream Android App — Walkthrough

We have created the Android application based on the database schema and functionality of the Telegram bot repository [sand_stream_bot](https://github.com/zeusfly-spb/sand_stream_bot).

## Architecture & Components

### 1. Data Models (`com.example.sandstream.data.model`)
Matched 1:1 with the Django backend models (`catalog` and `accounts` apps):
- `TelegramUser`: User information (telegram_id, username, role, phone).
- `MaterialType`: Bulk construction materials dictionary (sand, gravel, crushed stone, etc.).
- `City`: Locations in Saint Petersburg and Leningrad Region.
- `Listing`: Advertisements for leftover materials with pricing, quantities, contacts, and status.
- `Subscription`: User alert subscriptions.

### 2. Networking & API Client (`com.example.sandstream.data.api`)
- **Retrofit & OkHttp**: Configured to communicate with the Django REST Framework API endpoints.
- Base URL set to `http://10.0.2.2:8000/` (for Android emulator accessing localhost backend).
- `SandStreamApiService`: Endpoints for fetching listings, creating listings, materials, cities, user registration/lookup, and subscriptions.

### 3. ViewModels & UI (`com.example.sandstream.ui`)
- **Jetpack Compose + Material 3** UI design.
- **CatalogScreen**: Material and City filter chips, search bar, and LazyColumn of listings.
- **ListingDetailScreen**: Detailed view with price, quantity, address, and contact information.
- **CreateListingScreen**: Form for publishing new leftover material listings.
- **ProfileScreen**: Telegram ID authorization, user role management, and active subscriptions view.

## Verification
- **Gradle Build**: Successfully compiled and built (`BUILD SUCCESSFUL`).
