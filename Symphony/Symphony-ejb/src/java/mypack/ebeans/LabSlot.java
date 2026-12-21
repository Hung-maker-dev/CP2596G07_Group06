//-------------------------- MAIN ----------------------------//
//  Filename	:	LabSlot.java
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
@Table(name = "LabSlot")
public class LabSlot implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LabSlotID")
    private Integer labSlotID;

    @NotNull(message = "Please select: room")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "RoomID", nullable = false)
    private Room room;

    @NotNull(message = "Date is required")
    @Column(name = "SlotDate", nullable = false)
    private LocalDate slotDate;

    @NotNull(message = "Start time is required")
    @Column(name = "StartTime", nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Column(name = "EndTime", nullable = false)
    private LocalTime endTime;

    @NotNull(message = "Number of seats is required")
    @Min(value = 1, message = "Number of seats must be at least 1")
    @Column(name = "Seats", nullable = false)
    private Integer seats;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SupervisorID", nullable = true)
    private Faculty supervisor;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Open|Closed)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Open";

    public LabSlot() {}

    public Integer getLabSlotID() { return labSlotID; }
    public void setLabSlotID(Integer labSlotID) { this.labSlotID = labSlotID; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public LocalDate getSlotDate() { return slotDate; }
    public void setSlotDate(LocalDate slotDate) { this.slotDate = slotDate; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public Integer getSeats() { return seats; }
    public void setSeats(Integer seats) { this.seats = seats; }
    public Faculty getSupervisor() { return supervisor; }
    public void setSupervisor(Faculty supervisor) { this.supervisor = supervisor; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override public int hashCode() { return Objects.hash(labSlotID); }
    @Override public boolean equals(Object o) { if (!(o instanceof LabSlot x)) return false; return Objects.equals(labSlotID, x.labSlotID); }
    @Override public String toString() { return "LabSlot[" + labSlotID + "]"; }
}
