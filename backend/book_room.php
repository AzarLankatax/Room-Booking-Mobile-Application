<?php
require 'db_connect.php';

$user_id = $_POST['user_id'] ?? '';
$room_id = $_POST['room_id'] ?? '';
$check_in = $_POST['check_in'] ?? '';
$check_out = $_POST['check_out'] ?? '';
$guests = $_POST['guests'] ?? '';

if ($user_id === '' || $room_id === '' || $check_in === '' || $check_out === '' || $guests === '') {
    json_response(false, 'Missing required fields');
}

$stmt = $conn->prepare("INSERT INTO room_bookings (user_id, room_id, check_in, check_out, guests, status) VALUES (?,?,?,?,?, 'Booked')");
$stmt->bind_param('iissi', $user_id, $room_id, $check_in, $check_out, $guests);

if ($stmt->execute()) {
    json_response(true, 'Room booked');
} else {
    json_response(false, 'Failed to book room');
}

$stmt->close();
$conn->close();

