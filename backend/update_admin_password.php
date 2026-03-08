<?php
/**
 * One-time script: set admin password to admin123.
 * Open in browser: http://localhost/ecostay_api/update_admin_password.php
 * Then delete or rename this file for security.
 */

require 'db_connect.php';

$plain = 'admin123';
$hash = password_hash($plain, PASSWORD_DEFAULT);

$stmt = $conn->prepare("UPDATE users SET password = ? WHERE email = 'admin@ecostay.com'");
$stmt->bind_param('s', $hash);

if ($stmt->execute() && $stmt->affected_rows >= 0) {
    echo json_encode([
        'success' => true,
        'message' => 'Admin password updated. Login with admin@ecostay.com / admin123'
    ]);
} else {
    echo json_encode([
        'success' => false,
        'message' => 'No admin user found. Run database.sql first.'
    ]);
}

$stmt->close();
$conn->close();
