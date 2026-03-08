<?php
require 'db_connect.php';

$user_id = $_POST['user_id'] ?? '';

if ($user_id === '') {
    json_response(false, 'Missing user id');
}

$roomBookings = [];
$stmt = $conn->prepare("SELECT rb.*, r.name AS room_name, r.type, r.price_per_night 
                        FROM room_bookings rb 
                        JOIN rooms r ON rb.room_id = r.id 
                        WHERE rb.user_id = ? 
                        ORDER BY rb.created_at DESC");
$stmt->bind_param('i', $user_id);
$stmt->execute();
$result = $stmt->get_result();
while ($row = $result->fetch_assoc()) {
    $roomBookings[] = $row;
}
$stmt->close();

$activityBookings = [];
$stmt = $conn->prepare("SELECT ar.*, a.name AS activity_name, a.price, a.available_date 
                        FROM activity_reservations ar 
                        JOIN activities a ON ar.activity_id = a.id 
                        WHERE ar.user_id = ? 
                        ORDER BY ar.created_at DESC");
$stmt->bind_param('i', $user_id);
$stmt->execute();
$result = $stmt->get_result();
while ($row = $result->fetch_assoc()) {
    $activityBookings[] = $row;
}
$stmt->close();
$conn->close();

json_response(true, 'Bookings fetched', [
    'room_bookings' => $roomBookings,
    'activity_reservations' => $activityBookings
]);

