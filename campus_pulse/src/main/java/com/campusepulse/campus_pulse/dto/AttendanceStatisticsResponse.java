
package com.campusepulse.campus_pulse.dto;

public class AttendanceStatisticsResponse {

    private long totalRegistrations;
    private long attended;
    private long notAttended;
    private double attendanceRate;

    public AttendanceStatisticsResponse(
            long totalRegistrations,
            long attended,
            long notAttended,
            double attendanceRate) {

        this.totalRegistrations = totalRegistrations;
        this.attended = attended;
        this.notAttended = notAttended;
        this.attendanceRate = attendanceRate;
    }

    public long getTotalRegistrations() {
        return totalRegistrations;
    }

    public long getAttended() {
        return attended;
    }

    public long getNotAttended() {
        return notAttended;
    }

    public double getAttendanceRate() {
        return attendanceRate;
    }
}
