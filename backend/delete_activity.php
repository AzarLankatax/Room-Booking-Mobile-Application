<?php
require 'db_connect.php';

$id = $_POST['id'] ?? '';

if ($id === '') {
    json_response(false, 'Missing activity id');
}

$stmt = $conn->prepare("DELETE FROM activities WHERE id = ?");
$stmt->bind_param('i', $id);

if ($stmt->execute()) {
    json_response(true, 'Activity deleted');
} else {
    json_response(false, 'Failed to delete activity');
}

$stmt->close();
$conn->close();

