<?php
require 'db_connect.php';

$id = $_POST['id'] ?? '';

if ($id === '') {
    json_response(false, 'Missing room id');
}

$stmt = $conn->prepare("DELETE FROM rooms WHERE id = ?");
$stmt->bind_param('i', $id);

if ($stmt->execute()) {
    json_response(true, 'Room deleted');
} else {
    json_response(false, 'Failed to delete room');
}

$stmt->close();
$conn->close();

