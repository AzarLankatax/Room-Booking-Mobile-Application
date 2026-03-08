<?php
require 'db_connect.php';

$id = $_POST['id'] ?? '';
$name = $_POST['name'] ?? '';
$type = $_POST['type'] ?? '';
$description = $_POST['description'] ?? '';
$price_per_night = $_POST['price_per_night'] ?? '';
$image_url = $_POST['image_url'] ?? '';

if ($id === '' || $name === '' || $type === '' || $price_per_night === '') {
    json_response(false, 'Missing required fields');
}

$stmt = $conn->prepare("UPDATE rooms SET name=?, type=?, description=?, price_per_night=?, image_url=? WHERE id=?");
$stmt->bind_param('sssdsi', $name, $type, $description, $price_per_night, $image_url, $id);

if ($stmt->execute()) {
    json_response(true, 'Room updated');
} else {
    json_response(false, 'Failed to update room');
}

$stmt->close();
$conn->close();

