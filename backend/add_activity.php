<?php
require 'db_connect.php';

$name = $_POST['name'] ?? '';
$description = $_POST['description'] ?? '';
$price = $_POST['price'] ?? '';
$available_date = $_POST['available_date'] ?? '';
$max_participants = $_POST['max_participants'] ?? '';

if ($name === '' || $price === '' || $available_date === '' || $max_participants === '') {
    json_response(false, 'Missing required fields');
}

$stmt = $conn->prepare("INSERT INTO activities (name, description, price, available_date, max_participants) VALUES (?,?,?,?,?)");
$stmt->bind_param('ssdsi', $name, $description, $price, $available_date, $max_participants);

if ($stmt->execute()) {
    json_response(true, 'Activity added');
} else {
    json_response(false, 'Failed to add activity');
}

$stmt->close();
$conn->close();

