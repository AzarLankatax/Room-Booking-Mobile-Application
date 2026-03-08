<?php
require 'db_connect.php';

$type = isset($_GET['type']) ? $_GET['type'] : '';
$min_price = isset($_GET['min_price']) ? $_GET['min_price'] : '';
$max_price = isset($_GET['max_price']) ? $_GET['max_price'] : '';

$query = "SELECT * FROM rooms WHERE 1=1";
$params = [];
$types = '';

if ($type !== '') {
    $query .= " AND type = ?";
    $params[] = $type;
    $types .= 's';
}
if ($min_price !== '') {
    $query .= " AND price_per_night >= ?";
    $params[] = $min_price;
    $types .= 'd';
}
if ($max_price !== '') {
    $query .= " AND price_per_night <= ?";
    $params[] = $max_price;
    $types .= 'd';
}

$stmt = $conn->prepare($query);

if (!empty($params)) {
    $stmt->bind_param($types, ...$params);
}

$stmt->execute();
$result = $stmt->get_result();
$rooms = [];

while ($row = $result->fetch_assoc()) {
    $rooms[] = $row;
}

json_response(true, 'Rooms fetched', $rooms);

$stmt->close();
$conn->close();

