//-------------------------- MAIN ----------------------------//
//  Filename	:	ClassSession.java
//  Purpose		:	Entity ánh xạ bảng cơ sở dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.ebeans;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.*;
import java.util.Objects;

@Entity
@Table(name = "ClassSession")
public class ClassSession implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SessionID")
    private Integer sessionID;

    @NotNull(message = "Please select: class")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ClassID", nullable = false)
    private Clazz clazz;

    @NotNull(message = "Session date is required")
    @Column(name = "SessionDate", nullable = false)
    private LocalDate sessionDate;

    @NotNull(message = "Start time is required")
    @Column(name = "StartTime", nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Column(name = "EndTime", nullable = false)
    private LocalTime endTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FacultyID", nullable = true)
    private Faculty faculty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RoomID", nullable = true)
    private Room room;

    @Size(max = 150, message = "Topic can have up to 150 characters")
    @Column(name = "Topic", nullable = true, length = 150)
    private String topic;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Planned|Done|Cancelled)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Planned";

    public ClassSession() {}

    public Integer getSessionID() { return sessionID; }
    public void setSessionID(Integer sessionID) { this.sessionID = sessionID; }
    public Clazz getClazz() { return clazz; }
    public void setClazz(Clazz clazz) { this.clazz = clazz; }
    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public Faculty getFaculty() { return faculty; }
    public void setFaculty(Faculty faculty) { this.faculty = faculty; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override public int hashCode() { return Objects.hash(sessionID); }
    @Override public boolean equals(Object o) { if (!(o instanceof ClassSession x)) return false; return Objects.equals(sessionID, x.sessionID); }
    @Override public String toString() { return "ClassSession[" + sessionID + "]"; }
}
