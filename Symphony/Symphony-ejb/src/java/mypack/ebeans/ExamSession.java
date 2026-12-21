//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamSession.java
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
@Table(name = "ExamSession")
public class ExamSession implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ExamSessionID")
    private Integer examSessionID;

    @NotNull(message = "Please select: exam")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ExamID", nullable = false)
    private Exam exam;

    @NotNull(message = "Session date is required")
    @Column(name = "SessionDate", nullable = false)
    private LocalDate sessionDate;

    @NotNull(message = "Start time is required")
    @Column(name = "StartTime", nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Column(name = "EndTime", nullable = false)
    private LocalTime endTime;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Column(name = "Capacity", nullable = false)
    private Integer capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RoomID", nullable = true)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "InvigilatorID", nullable = true)
    private Faculty invigilator;

    public ExamSession() {}

    public Integer getExamSessionID() { return examSessionID; }
    public void setExamSessionID(Integer examSessionID) { this.examSessionID = examSessionID; }
    public Exam getExam() { return exam; }
    public void setExam(Exam exam) { this.exam = exam; }
    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public Faculty getInvigilator() { return invigilator; }
    public void setInvigilator(Faculty invigilator) { this.invigilator = invigilator; }

    @Override public int hashCode() { return Objects.hash(examSessionID); }
    @Override public boolean equals(Object o) { if (!(o instanceof ExamSession x)) return false; return Objects.equals(examSessionID, x.examSessionID); }
    @Override public String toString() { return "ExamSession[" + examSessionID + "]"; }
}
