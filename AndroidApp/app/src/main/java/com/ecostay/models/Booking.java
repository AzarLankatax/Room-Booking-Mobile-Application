package com.ecostay.models;

public class Booking {
    private final int id;
    private final String type; // "room" or "activity"
    private final String title;
    private final String dateInfo;
    private final String status;
    // Optional detail fields for admin edit
    private final int userId;
    private final int roomId;      // for type "room"
    private final int activityId; // for type "activity"
    private final String checkIn;
    private final String checkOut;
    private final int guests;
    private final String reservationDate;
    private final int participants;
    private final String userName;
    private final String roomName;
    private final String activityName;

    public Booking(int id, String type, String title, String dateInfo, String status,
                   int userId, int roomId, int activityId,
                   String checkIn, String checkOut, int guests,
                   String reservationDate, int participants,
                   String userName, String roomName, String activityName) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.dateInfo = dateInfo;
        this.status = status;
        this.userId = userId;
        this.roomId = roomId;
        this.activityId = activityId;
        this.checkIn = checkIn != null ? checkIn : "";
        this.checkOut = checkOut != null ? checkOut : "";
        this.guests = guests;
        this.reservationDate = reservationDate != null ? reservationDate : "";
        this.participants = participants;
        this.userName = userName != null ? userName : "";
        this.roomName = roomName != null ? roomName : "";
        this.activityName = activityName != null ? activityName : "";
    }

    /** Simple constructor for list display (e.g. guest bookings). */
    public Booking(int id, String type, String title, String dateInfo, String status) {
        this(id, type, title, dateInfo, status, 0, 0, 0, "", "", 1, "", 1, "", "", "");
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getDateInfo() { return dateInfo; }
    public String getStatus() { return status; }
    public int getUserId() { return userId; }
    public int getRoomId() { return roomId; }
    public int getActivityId() { return activityId; }
    public String getCheckIn() { return checkIn; }
    public String getCheckOut() { return checkOut; }
    public int getGuests() { return guests; }
    public String getReservationDate() { return reservationDate; }
    public int getParticipants() { return participants; }
    public String getUserName() { return userName; }
    public String getRoomName() { return roomName; }
    public String getActivityName() { return activityName; }
}

