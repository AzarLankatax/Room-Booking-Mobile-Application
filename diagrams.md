## EcoStay Retreat – Diagrams

This document collects diagram content that you can copy into your project report.  
Where Mermaid code is provided, you can render it using tools that support Mermaid (e.g. VS Code plugins, online Mermaid editors) or convert it into graphical diagrams.

---

## 1. System Architecture Diagram

**Description (for the report):**  
The EcoStay Retreat system follows a simple three‑tier architecture:

- **Presentation layer:** Native Android app (Java) running on an Android device or emulator.
- **Application / API layer:** PHP scripts hosted on an Apache web server via XAMPP.
- **Data layer:** MySQL database storing users, rooms, activities, and bookings.

The Android app communicates with the PHP backend over HTTP using Volley, and the backend uses SQL queries to interact with the MySQL database.

**Mermaid (component/architecture view):**

```mermaid
flowchart LR
    subgraph Mobile["Android Device / Emulator"]
        App["EcoStay Retreat\n(Android app – Java)"]
    end

    subgraph Server["XAMPP Server (Windows PC)"]
        Apache["Apache HTTP Server"]

        subgraph PHP_API["PHP API Layer"]
            LoginAPI["login.php"]
            RegisterAPI["register.php"]
            RoomsAPI["get_rooms.php\nbook_room.php\nadd/update/delete_room.php"]
            ActivitiesAPI["get_activities.php\nreserve_activity.php\nadd/update/delete_activity.php"]
            BookingsAPI["get_user_bookings.php\nget_all_bookings.php\ncancel_booking.php\nupdate_*_booking.php"]
            ProfileAPI["update_profile.php"]
        end

        subgraph DB["MySQL Database (ecostay)"]
            UsersTB["users"]
            RoomsTB["rooms"]
            RoomBookingsTB["room_bookings"]
            ActivitiesTB["activities"]
            ActivityResTB["activity_reservations"]
        end
    end

    App -- "HTTP (Volley)\nhttp://10.0.2.2/ecostay_api/" --> Apache
    Apache --> PHP_API

    LoginAPI --> UsersTB
    RegisterAPI --> UsersTB
    RoomsAPI --> RoomsTB
    RoomsAPI --> RoomBookingsTB
    ActivitiesAPI --> ActivitiesTB
    ActivitiesAPI --> ActivityResTB
    BookingsAPI --> RoomBookingsTB
    BookingsAPI --> ActivityResTB
    ProfileAPI --> UsersTB
```

---

## 2. Use Case Diagram

**Main actors:**

- **Guest** – normal user who books rooms and reserves activities.
- **Admin** – staff user who manages rooms, activities, and bookings.

**High-level use cases:**

- Register, Login / Logout
- View rooms, filter & sort rooms, view room details, book room
- View activities, view details, reserve activity
- View booking history, cancel own bookings
- Admin: manage rooms (CRUD), manage activities (CRUD), view & manage all bookings, manage own profile

**Mermaid (use case style diagram):**

```mermaid
flowchart LR
    Guest((Guest))
    Admin((Admin))

    subgraph UseCases["EcoStay Retreat App"]
        UC_Register["Register"]
        UC_Login["Login / Logout"]

        UC_ViewRooms["View & filter rooms"]
        UC_ViewRoomDetails["View room details"]
        UC_BookRoom["Book room"]

        UC_ViewActivities["View activities"]
        UC_ReserveActivity["Reserve activity"]

        UC_ViewBookings["View booking history"]
        UC_CancelOwnBooking["Cancel own booking"]

        UC_AdminManageRooms["Manage rooms (CRUD)"]
        UC_AdminManageActivities["Manage activities (CRUD)"]
        UC_AdminViewAllBookings["View all bookings"]
        UC_AdminEditBooking["Update / cancel any booking"]
        UC_UpdateProfile["Update profile"]
    end

    Guest --> UC_Register
    Guest --> UC_Login
    Guest --> UC_ViewRooms
    Guest --> UC_ViewRoomDetails
    Guest --> UC_BookRoom
    Guest --> UC_ViewActivities
    Guest --> UC_ReserveActivity
    Guest --> UC_ViewBookings
    Guest --> UC_CancelOwnBooking
    Guest --> UC_UpdateProfile

    Admin --> UC_Login
    Admin --> UC_AdminManageRooms
    Admin --> UC_AdminManageActivities
    Admin --> UC_AdminViewAllBookings
    Admin --> UC_AdminEditBooking
    Admin --> UC_UpdateProfile

    UC_BookRoom --- UC_ViewRoomDetails
    UC_CancelOwnBooking --- UC_ViewBookings
```

*(In a formal UML tool, you can redraw this as a traditional oval‑based use case diagram.)*

---

## 3. Activity Diagram – Room Booking Process

**Narrative:**  
This diagram represents the typical workflow when a guest books a room:

1. Guest navigates to Rooms.
2. Guest applies optional filters and selects a room.
3. Guest fills in booking form (dates, number of guests).
4. App validates the input.
5. App sends booking request to backend.
6. Backend stores booking and responds.
7. App shows success or error message; booking appears in My Bookings.

**Mermaid (activity / flow diagram):**

```mermaid
flowchart TD
    A[Guest opens Rooms screen] --> B[Optional: Set filters & sort options]
    B --> C[App loads filtered list of rooms]
    C --> D[Guest selects a room]
    D --> E[Room Details screen\nenter check-in, check-out, guests]
    E --> F{Validate input?}

    F -- "No" --> F1[Show validation error\n(e.g. missing dates)] --> E
    F -- "Yes" --> G[Send POST request to book_room.php]

    G --> H{Backend inserts booking\nin room_bookings?}
    H -- "Success" --> I[Return success response]
    H -- "Failure" --> J[Return error response]

    I --> K[Show success message\nClose Room Details]
    K --> L[Update My Bookings list]

    J --> M[Show error message\n(e.g. DB error)]
```

You can repeat a similar style for the **activity reservation** process if needed.

---

## 4. Class Diagram (Simplified)

This is a conceptual class diagram for the main domain classes on the Android side and how they relate to each other.

**Core classes:**

- `User` – represents logged-in user (id, name, email, role).
- `Room` – room information (id, name, type, description, price, imageUrl).
- `Activity` – activity information (id, name, description, price, date, maxParticipants, reservedCount).
- `Booking` – unified booking model used in the app’s booking lists (id, type, title, dateInfo, status, etc.).

*(The Android code also has Activities/Fragments and Adapters; for the report, you can focus on the domain classes.)*

**Mermaid (class diagram style):**

```mermaid
classDiagram
    class User {
        +int id
        +String name
        +String email
        +String role  // "guest" or "admin"
    }

    class Room {
        +int id
        +String name
        +String type  // "Cabin" or "EcoPod"
        +String description
        +double pricePerNight
        +String imageUrl
    }

    class Activity {
        +int id
        +String name
        +String description
        +double price
        +String availableDate
        +int maxParticipants
        +int reservedCount
        +boolean isFullyReserved()
    }

    class Booking {
        +int id
        +String type      // "room" or "activity"
        +String title
        +String dateInfo
        +String status
        +int userId
        +int roomId
        +int activityId
        +String checkIn
        +String checkOut
        +int guests
        +String reservationDate
        +int participants
    }

    User "1" --> "0..*" Booking : makes
    Room "1" --> "0..*" Booking : roomBookings
    Activity "1" --> "0..*" Booking : activityReservations
```

You can extend this diagram with UI classes (e.g. `RoomDetailsActivity`, `RoomsFragment`, `RoomAdapter`) if your report requires more implementation detail.

---

## 5. Entity–Relationship (ER) Diagram

This diagram focuses on the database entities and their relationships.

**Entities:**

- `users`
- `rooms`
- `room_bookings`
- `activities`
- `activity_reservations`

**Mermaid (ER style):**

```mermaid
erDiagram
    users {
        INT id PK
        VARCHAR name
        VARCHAR email
        VARCHAR password
        ENUM role  // 'guest','admin'
        TIMESTAMP created_at
    }

    rooms {
        INT id PK
        VARCHAR name
        ENUM type           // 'Cabin','EcoPod'
        TEXT description
        DECIMAL price_per_night
        VARCHAR image_url
    }

    room_bookings {
        INT id PK
        INT user_id FK
        INT room_id FK
        DATE check_in
        DATE check_out
        INT guests
        ENUM status         // 'Booked','Cancelled'
        TIMESTAMP created_at
    }

    activities {
        INT id PK
        VARCHAR name
        TEXT description
        DECIMAL price
        DATE available_date
        INT max_participants
    }

    activity_reservations {
        INT id PK
        INT user_id FK
        INT activity_id FK
        DATE reservation_date
        INT participants
        ENUM status          // 'Reserved','Cancelled'
        TIMESTAMP created_at
    }

    users ||--o{ room_bookings : "creates"
    rooms ||--o{ room_bookings : "is booked in"

    users ||--o{ activity_reservations : "makes"
    activities ||--o{ activity_reservations : "is reserved in"
```

---

## 6. Database Schema Diagram

The database schema can be shown as a table‑based relational diagram, summarising primary keys (PK) and foreign keys (FK).

**Tabular overview:**

- **users**
  - `id` (PK)
  - `name`
  - `email` (UNIQUE)
  - `password`
  - `role`
  - `created_at`

- **rooms**
  - `id` (PK)
  - `name`
  - `type`
  - `description`
  - `price_per_night`
  - `image_url`

- **room_bookings**
  - `id` (PK)
  - `user_id` (FK → users.id)
  - `room_id` (FK → rooms.id)
  - `check_in`
  - `check_out`
  - `guests`
  - `status`
  - `created_at`

- **activities**
  - `id` (PK)
  - `name`
  - `description`
  - `price`
  - `available_date`
  - `max_participants`

- **activity_reservations**
  - `id` (PK)
  - `user_id` (FK → users.id)
  - `activity_id` (FK → activities.id)
  - `reservation_date`
  - `participants`
  - `status`
  - `created_at`

You can present this as a **schema diagram** in your report, using boxes for tables and lines to show FKs, or reuse the ER diagram above as the schema view.

---

## 7. User Interface (UI) Wireframe / Screen Design Diagrams

Below are simple text‑based wireframes you can convert into proper sketches or design tool mockups.

### 7.1 Login Screen Wireframe

```text
+--------------------------------------+
|          EcoStay Retreat             |
|                                      |
|  [ Email ________________________ ]  |
|  [ Password _____________________ ]  |
|                                      |
|          [   Login button   ]        |
|                                      |
|   Don't have an account? [Register]  |
+--------------------------------------+
```

### 7.2 Guest Home Screen

```text
+--------------------------------------+
|  Header / Hero banner                |
|  "Escape to EcoStay Retreat"         |
|--------------------------------------|
|  [ Rooms        ]  [ Activities  ]   |
|                                      |
|  [ Restaurants ]  [ Community   ]    |
|                                      |
|   (Featured cards / tips ...)        |
|--------------------------------------|
| Home | Rooms | Activities |Bookings |Profile|
+--------------------------------------+
```

### 7.3 Room Listing + Filters

```text
+--------------------------------------+
|  Filter & sort rooms                 |
|  Room type: [ All v ]                |
|  Min price: [ 0     ]  Max: [ Any ]  |
|  Sort by:   [ Price low to high v ]  |
|  [ Apply ]                            |
|--------------------------------------|
|  [ Room card:                        |
|    Name, type chip, LKR price,       |
|    short description, optional image ]|
|  [ Room card ... ]                   |
|  ...                                 |
+--------------------------------------+
```

You can repeat this style for:

- Room Details screen.
- Activities tab + Activity Details.
- My Bookings.
- Admin Dashboard.
- Admin Rooms / Activities / Bookings / Profile.

---

## 8. Sequence Diagram (Login / Booking Flow)

### 8.1 Sequence Diagram – Login

**Narrative:**  
This sequence diagram shows interactions during the login process between the Guest, the Android app, the PHP API, and the database.

**Mermaid (sequence):**

```mermaid
sequenceDiagram
    actor Guest
    participant App as Android App
    participant API as PHP API (login.php)
    participant DB as MySQL (users)

    Guest->>App: Enter email & password\nTap Login
    App->>API: POST /login.php (email, password)
    API->>DB: SELECT user WHERE email = ?
    DB-->>API: User row (id, name, email, hash, role)
    API->>API: password_verify()
    API-->>App: JSON { success, message, user, role }
    App->>App: Store user info & role\nNavigate to correct dashboard
    App-->>Guest: Show Home / Admin Dashboard
```

### 8.2 Sequence Diagram – Room Booking

```mermaid
sequenceDiagram
    actor Guest
    participant App as Android App
    participant API as PHP API (book_room.php)
    participant DB as MySQL (rooms, room_bookings)

    Guest->>App: Select room\nOpen Room Details
    Guest->>App: Enter dates & guests\nTap "Book room"
    App->>API: POST /book_room.php\n(user_id, room_id, check_in, check_out, guests)
    API->>DB: INSERT INTO room_bookings(...)
    DB-->>API: Insert result (success or error)
    API-->>App: JSON { success, message }
    App->>App: If success, update My Bookings
    App-->>Guest: Show confirmation or error message
```

You can adapt this pattern for **activity reservation**, **cancel booking**, or **admin CRUD actions** as additional sequence diagrams if required by your report.

---

These diagram descriptions and Mermaid models are designed to match the EcoStay Retreat implementation in your project.  
You can paste them into your report or use them as a basis for drawing polished diagrams in a UML or diagramming tool.

