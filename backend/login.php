<?php
require 'db_connect.php';

$email = isset($_POST['email']) ? trim($_POST['email']) : '';
$password = isset($_POST['password']) ? $_POST['password'] : '';

if ($email === '' || $password === '') {
    json_response(false, 'Missing email or password');
}

$stmt = $conn->prepare("SELECT id, name, email, password, role FROM users WHERE email = ?");
$stmt->bind_param('s', $email);
$stmt->execute();
$result = $stmt->get_result();

if ($row = $result->fetch_assoc()) {
    if (password_verify($password, $row['password'])) {
        unset($row['password']);
        json_response(true, 'Login successful', $row);
    } else {
        json_response(false, 'Invalid credentials');
    }
} else {
    json_response(false, 'User not found');
}

$stmt->close();
$conn->close();

