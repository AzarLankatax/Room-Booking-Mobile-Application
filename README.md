## EcoStay Retreat – Android + PHP (XAMPP) Project

EcoStay Retreat is a **simple native Android app (Java)** with a **PHP + MySQL backend (XAMPP)** for managing an eco-resort.

- **Guest role**
  - Register / Login
  - View & filter **rooms**, view details, book rooms
  - View & book **activities** (with capacity handling)
  - View **My Bookings** (rooms + activities), cancel own bookings
  - Manage profile, receive local reminders for upcoming activities
- **Admin role**
  - Login as **admin**
  - Manage **rooms** (Create / Read / Update / Delete)
  - Manage **activities** (Create / Read / Update / Delete)
  - View all **room bookings** and **activity bookings**
  - Update / cancel bookings, manage own profile

The UI is a modern Material-style design with cards, bottom navigation and a clear separation between guest and admin dashboards.

---

## Project Structure

- **`backend/`** – PHP API for XAMPP
  - `database.sql` – creates the `ecostay` database and tables.
  - `seeds.sql` – inserts sample rooms, activities, a test guest, and a few bookings.
  - `db_connect.php` – MySQL connection (`localhost`, `root`, empty password, DB `ecostay` by default).
  - `login.php`, `register.php`, `get_rooms.php`, `get_activities.php`, `book_room.php`, `reserve_activity.php`, `get_user_bookings.php`, `get_all_bookings.php`, `cancel_booking.php`, etc.
  - `update_admin_password.php` – helper script to reset the admin password to `admin123` if needed.
- **`AndroidApp/`** – Android Studio project (module `app`)
  - Native Java, AndroidX, Material Components, Volley, Glide.
  - API base URL is configured in `AndroidApp/app/src/main/java/com/ecostay/network/ApiConstants.java`.
- **`BACKEND_SETUP.md`** – quick troubleshooting guide for **“Network error / Connection timed out”** between emulator and XAMPP.
- **`diagrams.md`** – diagrams (architecture, use cases, ER, sequence, etc.) for reports.
- **`.gitignore`** – excludes build outputs, IDE files, and local config from Git.

---

## Getting the project from GitHub

If the project is hosted on GitHub:

1. Install **Git** for Windows if needed.
2. Clone the repository (replace `YOUR_USERNAME` and `YOUR_REPO` with your GitHub details):
   ```bash
   git clone https://github.com/YOUR_USERNAME/YOUR_REPO.git mobileApp
   cd mobileApp
   ```
3. Follow the setup steps below (Prerequisites, Backend, Android).

---

## Pushing this project to GitHub

1. Create a **new repository** on GitHub (do not add a README or .gitignore if the project already has them).
2. In the project folder (`mobileApp`), initialise Git and add the remote (replace the URL with your repo URL):
   ```bash
   git init
   git add .
   git commit -m "Initial commit: EcoStay Retreat Android + PHP backend"
   git branch -M main
   git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
   git push -u origin main
   ```
3. The **`.gitignore`** in this project excludes build folders, `local.properties`, IDE files, and other generated or local-only files, so only source code and config you need are committed.

---

## 1. Prerequisites (Windows)

- **Windows 10/11**
- **XAMPP for Windows** (Apache + MySQL + PHP)
- **Android Studio** (latest stable, with Android SDK 34 + JDK)
- Optional but recommended: **Git**

> All paths below assume the project is at  
> `C:\Users\Dell\Desktop\Projects\mobileApp`

---

## 2. Backend Setup (XAMPP + MySQL)

### 2.1 Install and start XAMPP

1. Download XAMPP for Windows from the official site and install it (default path is usually `C:\xampp`).
2. Open **XAMPP Control Panel**.
3. Start **Apache** and **MySQL**.
4. Both services should show **Running** in green.

### 2.2 Copy backend API into `htdocs`

1. In File Explorer, go to your Mobile App project and copy the folder called "backend":
   - `C:\Users\Dell\Desktop\Projects\mobileApp\backend`
2. In another window, open your XAMPP `htdocs` folder:
   - `C:\xampp\htdocs\`
3. Create a new folder **`ecostay_api`** inside `htdocs`:
   - Final path: `C:\xampp\htdocs\ecostay_api\`
4. **Copy all files** from `backend\` into that folder:
   - After copying, you should have files like:
     - `C:\xampp\htdocs\ecostay_api\login.php`
     - `C:\xampp\htdocs\ecostay_api\get_rooms.php`
     - `C:\xampp\htdocs\ecostay_api\db_connect.php`

### 2.3 Create the database and tables

1. Open your browser on Windows and go to:
   - `http://localhost/phpmyadmin/`
2. In phpMyAdmin:
   - Click the **SQL** tab.
   - Open `C:\Users\Dell\Desktop\Projects\mobileApp\backend\database.sql` in a text editor.
   - Copy the entire SQL content and paste it into the SQL window.
   - Click **Go** to execute.
3. This will:
   - Create the database **`ecostay`**.
   - Create all tables: `users`, `rooms`, `room_bookings`, `activities`, `activity_reservations`.
   - Insert the default **admin** user:
     - Email: `admin@ecostay.com`
     - Password hash stored in DB (you will reset it to `admin123` in the next step if needed).

### 2.4 Seed sample data (rooms, activities, guest)

1. In phpMyAdmin, **select the `ecostay` database** from the left sidebar.
2. Click the **SQL** tab again.
3. Open `C:\Users\Dell\Desktop\Projects\mobileApp\backend\seeds.sql` in a text editor.
4. Copy its contents and paste into the SQL window.
5. Click **Go**.

This will add:
- Several **rooms** and **activities**.
- A **test guest user**:
  - Email: `guest@test.com`
  - Password: `password`
- A couple of sample bookings for that guest.

> Note: Running `seeds.sql` multiple times will add duplicate room/activity rows. Only run it once on a fresh database unless you intentionally want duplicates.

### 2.5 Verify database connection settings

Open:
- `C:\Users\Dell\Desktop\Projects\mobileApp\backend\db_connect.php`

By default it uses:

```php
$DB_HOST = 'localhost';
$DB_USER = 'root';
$DB_PASS = '';
$DB_NAME = 'ecostay';
```

If your MySQL **root** user has a password, update `$DB_PASS` accordingly. Make sure the database name matches exactly `ecostay`.

> You do **not** need a `.env` file for this project. The DB settings are inside `db_connect.php`.

### 2.6 Reset admin password (if login fails)

If you cannot log in as admin:

1. In your browser, open:
   - `http://localhost/ecostay_api/update_admin_password.php`
2. You should see a JSON response like:
   - `{"success":true,"message":"Admin password updated. Login with admin@ecostay.com / admin123"}`

After that, use:
- **Admin email**: `admin@ecostay.com`
- **Admin password**: `admin123`

> For security, you can delete or rename `update_admin_password.php` once the password is set.

### 2.7 Test API endpoints from the browser

1. While Apache + MySQL are running, open:
   - `http://localhost/ecostay_api/get_rooms.php`
2. You should see JSON like:
   - `{"success":true,"message":"Rooms fetched","data":[...]}`
3. Similarly test:
   - `http://localhost/ecostay_api/get_activities.php`

If you see **404** or a PHP error:
- Confirm that all files from `backend\` are in `C:\xampp\htdocs\ecostay_api\`.
- Confirm that the **Apache** service is running.

For deeper connection troubleshooting, read `BACKEND_SETUP.md` in this project.

---

## 3. Android App Setup (Android Studio)

### 3.1 Open the project

1. Start **Android Studio**.
2. Choose **“Open an existing project”**.
3. Select the folder:
   - `C:\Users\Dell\Desktop\Projects\mobileApp\AndroidApp`
4. Let Gradle sync and download dependencies.

### 3.2 Android configuration recap

Key configuration files:

- `AndroidApp/app/src/main/java/com/ecostay/network/ApiConstants.java`

```java
public class ApiConstants {
    public static final String BASE_URL = "http://10.0.2.2/ecostay_api/";
    // ...
}
```

- `AndroidApp/app/src/main/res/xml/network_security_config.xml`

```xml
<network-security-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="true">10.0.2.2</domain>
        <domain includeSubdomains="true">localhost</domain>
        <domain includeSubdomains="true">127.0.0.1</domain>
    </domain-config>
</network-security-config>
```

This means:
- On the **Android emulator**, `10.0.2.2` points to your Windows host.
- The app can call `http://10.0.2.2/ecostay_api/...` over HTTP (no HTTPS needed for local dev).

> If you intend to run the app on a **physical Android device** on the same Wi‑Fi network, change `BASE_URL` to your PC’s LAN IP, for example:
> `http://192.168.1.50/ecostay_api/` and ensure your firewall allows that.

### 3.3 Run on the emulator

1. In Android Studio, open **Tools → Device Manager**.
2. Create an **Android Virtual Device (AVD)** if you don’t have one (e.g. Pixel 5, API 34).
3. Make sure XAMPP’s Apache + MySQL are running and that `http://localhost/ecostay_api/get_rooms.php` works on the PC.
4. In Android Studio, click **Run ▶** and choose your emulator.

The emulator will:
- Connect to your PHP backend at `http://10.0.2.2/ecostay_api/`.

If you see **“Network error”** in the app:
- Double-check steps in **`BACKEND_SETUP.md`** (firewall, Apache/MySQL status, and confirm the browser call to `http://localhost/ecostay_api/get_rooms.php` works).

---

## 4. Logging In and Testing

After everything is running:

### 4.1 Guest account (from `seeds.sql`)

- **Email**: `guest@test.com`
- **Password**: `password`

As a guest you can:
- Browse rooms and activities.
- Book a room (via room details screen).
- Reserve an activity (via activity details screen with participant count).
- View **My Bookings** and cancel own bookings.

### 4.2 Admin account

If you ran `update_admin_password.php`:

- **Email**: `admin@ecostay.com`
- **Password**: `admin123`

As admin you can:
- Access the **Admin Dashboard**.
- Manage rooms & activities (CRUD).
- View all bookings (room + activity).
- Edit / cancel bookings.
- Edit admin profile and logout.

---

## 5. Typical Workflow on a Fresh Windows Machine

1. **Install XAMPP**, start **Apache + MySQL**.
2. **Copy backend**:
   - From `mobileApp\backend\` to `C:\xampp\htdocs\ecostay_api\`.
3. **Create DB**:
   - Run `database.sql` in phpMyAdmin (creates `ecostay` and tables).
4. **Seed data**:
   - Run `seeds.sql` in phpMyAdmin (adds rooms, activities, guest, sample bookings).
5. **Check db_connect.php**:
   - Adjust MySQL password if your root user has one.
6. **(Optional) Reset admin password**:
   - Open `http://localhost/ecostay_api/update_admin_password.php` once.
7. **Test API in browser**:
   - `http://localhost/ecostay_api/get_rooms.php` should return JSON.
8. **Open Android project**:
   - `AndroidApp` folder in Android Studio, let Gradle sync.
9. **Run on emulator**:
   - Ensure Apache + MySQL are running.
   - Press Run; login with **guest** or **admin** accounts.

At this point you should be able to fully use the EcoStay Retreat app (guest and admin flows) on a **fresh Windows + XAMPP + Android Studio** environment.

