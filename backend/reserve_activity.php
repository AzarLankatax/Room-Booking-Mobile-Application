<?php
require 'db_connect.php';

$user_id = $_POST['user_id'] ?? '';
$activity_id = $_POST['activity_id'] ?? '';
$reservation_date = $_POST['reservation_date'] ?? '';
$participants = (int) ($_POST['participants'] ?? 0);

if ($user_id === '' || $activity_id === '' || $reservation_date === '' || $participants < 1) {
    json_response(false, 'Missing required fields');
}

// Check capacity: total reserved participants (non-cancelled) + new participants must not exceed max
$check = $conn->prepare("
    SELECT a.max_participants,
           COALESCE(SUM(ar.participants), 0) AS current_reserved
    FROM activities a
    LEFT JOIN activity_reservations ar ON ar.activity_id = a.id AND ar.status != 'Cancelled'
    WHERE a.id = ?
    GROUP BY a.id
");
$check->bind_param('i', $activity_id);
$check->execute();
$res = $check->get_result();
if ($res->num_rows === 0) {
    $check->close();
    json_response(false, 'Activity not found');
}
$row = $res->fetch_assoc();
$max = (int) $row['max_participants'];
$current = (int) $row['current_reserved'];
$check->close();

if ($current + $participants > $max) {
    json_response(false, 'Activity is fully reserved or not enough spots');
}

$stmt = $conn->prepare("INSERT INTO activity_reservations (user_id, activity_id, reservation_date, participants, status) VALUES (?,?,?,?, 'Reserved')");
$stmt->bind_param('iisi', $user_id, $activity_id, $reservation_date, $participants);

if ($stmt->execute()) {
    json_response(true, 'Activity reserved');
} else {
    json_response(false, 'Failed to reserve activity');
}

$stmt->close();
$conn->close();

