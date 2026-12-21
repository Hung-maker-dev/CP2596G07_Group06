//-------------------------- MAIN ----------------------------//
//  Filename	:	Room.java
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
@Table(name = "Room")
public class Room implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RoomID")
    private Integer roomID;

    @NotNull(message = "Please select: branch")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BranchID", nullable = false)
    private Branch branch;

    @NotBlank(message = "Room name is required")
    @Size(max = 100, message = "Room name can have up to 100 characters")
    @Column(name = "RoomName", nullable = false, length = 100)
    private String roomName;

    @NotBlank(message = "Room type is required")
    @Size(max = 10, message = "Room type can have up to 10 characters")
    @Pattern(regexp = "^(Classroom|ExamHall|Lab)$", message = "Room type is not valid")
    @Column(name = "RoomType", nullable = false, length = 10)
    private String roomType;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Column(name = "Capacity", nullable = false)
    private Integer capacity;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Active|Inactive)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Active";

    public Room() {}

    public Integer getRoomID() { return roomID; }
    public void setRoomID(Integer roomID) { this.roomID = roomID; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override public int hashCode() { return Objects.hash(roomID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Room x)) return false; return Objects.equals(roomID, x.roomID); }
    @Override public String toString() { return "Room[" + roomID + "]"; }
}
