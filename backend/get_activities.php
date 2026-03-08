<?php
require 'db_connect.php';

// Fetch activities with reserved count (non-cancelled only) to determine availability
$sql = "SELECT a.*,
        COALESCE((
            SELECT SUM(ar.participants)
            FROM activity_reservations ar
            WHERE ar.activity_id = a.id AND ar.status != 'Cancelled'
        ), 0) AS reserved_count
        FROM activities a
        ORDER BY a.available_date ASC";
$stmt = $conn->prepare($sql);
$stmt->execute();
$result = $stmt->get_result();
$activities = [];

while ($row = $result->fetch_assoc()) {
    $reserved = (int) $row['reserved_count'];
    $max = (int) $row['max_participants'];
    // Only fully reserved when there is a positive capacity and it's reached
    $row['is_fully_reserved'] = ($max > 0 && $reserved >= $max);
    $activities[] = $row;
}

json_response(true, 'Activities fetched', $activities);

$stmt->close();
$conn->close();

