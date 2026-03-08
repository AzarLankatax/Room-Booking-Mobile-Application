# EcoStay – Fix "Network error" / Connection timeout

The app talks to your PC at **http://10.0.2.2/ecostay_api/** (emulator → your machine). If you see "Network error" or "Connection timed out", check the following.

## 1. XAMPP is running

- Open **XAMPP Control Panel**
- Start **Apache** and **MySQL**
- Both should show "Running" in green

## 2. API folder is in the right place

- Copy **all files** from `mobileApp\backend\` into:
  **`C:\xampp\htdocs\ecostay_api\`**
- So this URL exists on your PC:  
  `C:\xampp\htdocs\ecostay_api\login.php`

## 3. Test from your PC browser

On your **Windows machine** (not in the emulator), open:

**http://localhost/ecostay_api/get_rooms.php**

- You should see JSON, e.g. `{"success":true,"message":"Rooms fetched","data":[]}`  
- If you get "page not found" or an error, the API is not correctly installed or Apache is not running.

## 4. Windows Firewall (if emulator still can’t connect)

The emulator connects to your PC like another device. If it still times out:

- Open **Windows Defender Firewall** → **Allow an app or feature through Windows Defender Firewall**
- Find **Apache HTTP Server** (or "httpd") and allow it for **Private** (and **Public** if you use it)
- Or temporarily turn off the firewall once to test (turn it back on after)

## 5. Rebuild and run the app

- In Android Studio: **Build → Rebuild Project**
- Run the app on the **emulator** again and try Login.

---

**Summary:** Apache must be running, PHP files must be in `C:\xampp\htdocs\ecostay_api\`, and `http://localhost/ecostay_api/get_rooms.php` must work in your PC browser. The app was updated to allow HTTP to `10.0.2.2` so the emulator can reach your XAMPP server.
