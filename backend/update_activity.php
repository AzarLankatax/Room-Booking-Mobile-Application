<?php
require 'db_connect.php';

$id = $_POST['id'] ?? '';
$name = $_POST['name'] ?? '';
$description = $_POST['description'] ?? '';
$price = $_POST['price'] ?? '';
$available_date = $_POST['available_date'] ?? '';
$max_participants = $_POST['max_participants'] ?? '';

if ($id === '' || $name === '' || $price === '' || $available_date === '' || $max_participants === '') {
    json_response(false, 'Missing required fields');
}

$stmt = $conn->prepare("UPDATE activities SET name=?, description=?, price=?, available_date=?, max_participants=? WHERE id=?");
$stmt->bind_param('ssdsii', $name, $description, $price, $available_date, $max_participants, $id);

if ($stmt->execute()) {
    json_response(true, 'Activity updated');
} else {
    json_response(false, 'Failed to update activity');
}

$stmt->close();
$conn->close();

