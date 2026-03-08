<?php
require 'db_connect.php';

$roomBookings = [];
$stmt = $conn->prepare("SELECT rb.*, u.name AS user_name, r.name AS room_name 
                        FROM room_bookings rb
                        JOIN users u ON rb.user_id = u.id
                        JOIN rooms r ON rb.room_id = r.id
                        ORDER BY rb.created_at DESC");
$stmt->execute();
$result = $stmt->get_result();
while ($row = $result->fetch_assoc()) {
    $roomBookings[] = $row;
}
$stmt->close();

$activityBookings = [];
$stmt = $conn->prepare("SELECT ar.*, u.name AS user_name, a.name AS activity_name 
                        FROM activity_reservations ar
                        JOIN users u ON ar.user_id = u.id
                        JOIN activities a ON ar.activity_id = a.id
                        ORDER BY ar.created_at DESC");
$stmt->execute();
$result = $stmt->get_result();
while ($row = $result->fetch_assoc()) {
    $activityBookings[] = $row;
}
$stmt->close();
$conn->close();

json_response(true, 'All bookings fetched', [
    'room_bookings' => $roomBookings,
    'activity_reservations' => $activityBookings
]);

