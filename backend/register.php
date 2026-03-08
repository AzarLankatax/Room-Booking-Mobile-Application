<?php
require 'db_connect.php';

$name = isset($_POST['name']) ? trim($_POST['name']) : '';
$email = isset($_POST['email']) ? trim($_POST['email']) : '';
$password = isset($_POST['password']) ? $_POST['password'] : '';
$role = 'guest';

if ($name === '' || $email === '' || $password === '') {
    json_response(false, 'Missing required fields');
}

$stmt = $conn->prepare("SELECT id FROM users WHERE email = ?");
$stmt->bind_param('s', $email);
$stmt->execute();
$stmt->store_result();

if ($stmt->num_rows > 0) {
    $stmt->close();
    json_response(false, 'Email already registered');
}
$stmt->close();

$hashed = password_hash($password, PASSWORD_DEFAULT);

$stmt = $conn->prepare("INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)");
$stmt->bind_param('ssss', $name, $email, $hashed, $role);

if ($stmt->execute()) {
    json_response(true, 'Registration successful');
} else {
    json_response(false, 'Registration failed');
}

$stmt->close();
$conn->close();

