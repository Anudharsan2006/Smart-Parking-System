# Smart Parking Backend

This is a simple Spring Boot backend for the Smart Parking System.

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Running the Application

1. Navigate to the project directory:
   ```
   cd smart-parking-backend
   ```

2. Build the project:
   ```
   mvn clean install
   ```

3. Run the application:
   ```
   mvn spring-boot:run
   ```

The backend will start on http://localhost:8080

## API Endpoints

- GET /api/users - Get all users
- POST /api/users - Create user
- POST /api/users/login - Login
- PUT /api/users/{id} - Update user
- DELETE /api/users/{id} - Delete user

- GET /api/bookings - Get all bookings
- POST /api/bookings - Create booking
- PUT /api/bookings/{id} - Update booking
- DELETE /api/bookings/{id} - Delete booking

- GET /api/slots - Get all slots
- POST /api/slots - Create slot
- PUT /api/slots/{id} - Update slot
- DELETE /api/slots/{id} - Delete slot

## Database

Uses H2 in-memory database. Data is reset on restart.

Initial data:
- Admin user: admin@example.com / admin123
- 10 parking slots (1-10), all available

## Frontend

Open the smart_parking_full.html in a browser to use the frontend.