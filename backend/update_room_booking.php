<?php
require 'db_connect.php';

$id = $_POST['id'] ?? '';
$check_in = $_POST['check_in'] ?? '';
$check_out = $_POST['check_out'] ?? '';
$guests = $_POST['guests'] ?? '';
$status = $_POST['status'] ?? '';

if ($id === '' || $check_in === '' || $check_out === '' || $guests === '') {
    json_response(false, 'Missing required fields');
}

$status = in_array($status, ['Booked', 'Cancelled']) ? $status : 'Booked';
$guests = max(1, (int) $guests);

$stmt = $conn->prepare("UPDATE room_bookings SET check_in=?, check_out=?, guests=?, status=? WHERE id=?");
$stmt->bind_param('ssisi', $check_in, $check_out, $guests, $status, $id);

if ($stmt->execute() && $stmt->affected_rows >= 0) {
    json_response(true, 'Room booking updated');
} else {
    json_response(false, 'Failed to update booking');
}

$stmt->close();
$conn->close();
