<?php
require 'db_connect.php';

$name = $_POST['name'] ?? '';
$type = $_POST['type'] ?? '';
$description = $_POST['description'] ?? '';
$price_per_night = $_POST['price_per_night'] ?? '';
$image_url = $_POST['image_url'] ?? '';

if ($name === '' || $type === '' || $price_per_night === '') {
    json_response(false, 'Missing required fields');
}

$stmt = $conn->prepare("INSERT INTO rooms (name, type, description, price_per_night, image_url) VALUES (?,?,?,?,?)");
$stmt->bind_param('sssds', $name, $type, $description, $price_per_night, $image_url);

if ($stmt->execute()) {
    json_response(true, 'Room added');
} else {
    json_response(false, 'Failed to add room');
}

$stmt->close();
$conn->close();

