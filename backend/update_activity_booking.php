<?php
require 'db_connect.php';

$id = $_POST['id'] ?? '';
$reservation_date = $_POST['reservation_date'] ?? '';
$participants = $_POST['participants'] ?? '';
$status = $_POST['status'] ?? '';

if ($id === '' || $reservation_date === '' || $participants === '') {
    json_response(false, 'Missing required fields');
}

$status = in_array($status, ['Reserved', 'Cancelled']) ? $status : 'Reserved';
$participants = max(1, (int) $participants);

$stmt = $conn->prepare("UPDATE activity_reservations SET reservation_date=?, participants=?, status=? WHERE id=?");
$stmt->bind_param('sisi', $reservation_date, $participants, $status, $id);

if ($stmt->execute() && $stmt->affected_rows >= 0) {
    json_response(true, 'Activity booking updated');
} else {
    json_response(false, 'Failed to update booking');
}

$stmt->close();
$conn->close();
