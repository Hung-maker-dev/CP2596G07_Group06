//-------------------------- MAIN ----------------------------//
//  Filename	:	LabBooking.java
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
@Table(name = "LabBooking")
public class LabBooking implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BookingID")
    private Integer bookingID;

    @NotNull(message = "Please select: lab time slot")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "LabSlotID", nullable = false)
    private LabSlot labSlot;

    @NotNull(message = "Please select: student")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "StudentID", nullable = false)
    private Student student;

    @Min(value = 1, message = "Seat number must be at least 1")
    @Column(name = "SeatNo", nullable = true)
    private Integer seatNo;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Booked|Cancelled|Attended|NoShow)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Booked";

    @Column(name = "CheckInAt", nullable = true)
    private LocalDateTime checkInAt;

    @Column(name = "CheckOutAt", nullable = true)
    private LocalDateTime checkOutAt;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public LabBooking() {}

    public Integer getBookingID() { return bookingID; }
    public void setBookingID(Integer bookingID) { this.bookingID = bookingID; }
    public LabSlot getLabSlot() { return labSlot; }
    public void setLabSlot(LabSlot labSlot) { this.labSlot = labSlot; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Integer getSeatNo() { return seatNo; }
    public void setSeatNo(Integer seatNo) { this.seatNo = seatNo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCheckInAt() { return checkInAt; }
    public void setCheckInAt(LocalDateTime checkInAt) { this.checkInAt = checkInAt; }
    public LocalDateTime getCheckOutAt() { return checkOutAt; }
    public void setCheckOutAt(LocalDateTime checkOutAt) { this.checkOutAt = checkOutAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hash(bookingID); }
    @Override public boolean equals(Object o) { if (!(o instanceof LabBooking x)) return false; return Objects.equals(bookingID, x.bookingID); }
    @Override public String toString() { return "LabBooking[" + bookingID + "]"; }
}
