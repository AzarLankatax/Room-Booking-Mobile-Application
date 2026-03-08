<?php
require 'db_connect.php';

$type = $_POST['type'] ?? ''; // 'room' or 'activity'
$id = $_POST['id'] ?? '';

if ($type === '' || $id === '') {
    json_response(false, 'Missing type or id');
}

if ($type === 'room') {
    $stmt = $conn->prepare("UPDATE room_bookings SET status='Cancelled' WHERE id=?");
} else {
    $stmt = $conn->prepare("UPDATE activity_reservations SET status='Cancelled' WHERE id=?");
}

$stmt->bind_param('i', $id);

if ($stmt->execute()) {
    json_response(true, 'Booking cancelled');
} else {
    json_response(false, 'Failed to cancel booking');
}

$stmt->close();
$conn->close();

