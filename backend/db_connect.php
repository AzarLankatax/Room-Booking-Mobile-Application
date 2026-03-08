<?php
header('Content-Type: application/json');

$DB_HOST = 'localhost';
$DB_USER = 'root';
$DB_PASS = '';
$DB_NAME = 'ecostay';

$conn = new mysqli($DB_HOST, $DB_USER, $DB_PASS, $DB_NAME);

if ($conn->connect_error) {
    http_response_code(500);
    echo json_encode([
        'success' => false,
        'message' => 'Database connection failed'
    ]);
    exit;
}

$conn->set_charset('utf8mb4');

function json_response($success, $message = '', $data = null) {
    $resp = ['success' => $success, 'message' => $message];
    if ($data !== null) {
        $resp['data'] = $data;
    }
    echo json_encode($resp);
    exit;
}

