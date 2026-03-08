<?php
require 'db_connect.php';

$user_id = $_POST['user_id'] ?? '';
$name = $_POST['name'] ?? '';
$email = $_POST['email'] ?? '';
$password = $_POST['password'] ?? '';

if ($user_id === '' || $name === '') {
    json_response(false, 'Missing user id or name');
}

// If email is provided, ensure it is unique (excluding this user)
if ($email !== '') {
    $check = $conn->prepare("SELECT id FROM users WHERE email = ? AND id <> ?");
    $check->bind_param('si', $email, $user_id);
    $check->execute();
    $check->store_result();
    if ($check->num_rows > 0) {
        $check->close();
        json_response(false, 'Email already in use');
    }
    $check->close();
}

// Build dynamic update query
$fields = "name = ?";
$types = 's';
$params = [$name];

if ($email !== '') {
    $fields .= ", email = ?";
    $types .= 's';
    $params[] = $email;
}

if ($password !== '') {
    $hashed = password_hash($password, PASSWORD_DEFAULT);
    $fields .= ", password = ?";
    $types .= 's';
    $params[] = $hashed;
}

$fields .= " WHERE id = ?";
$types .= 'i';
$params[] = $user_id;

$sql = "UPDATE users SET " . $fields;
$stmt = $conn->prepare($sql);

// Bind params dynamically
$stmt->bind_param($types, ...$params);

if ($stmt->execute()) {
    json_response(true, 'Profile updated');
} else {
    json_response(false, 'Failed to update profile');
}

$stmt->close();
$conn->close();

