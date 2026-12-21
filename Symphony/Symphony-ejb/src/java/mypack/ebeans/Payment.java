//-------------------------- MAIN ----------------------------//
//  Filename	:	Payment.java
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
@Table(name = "Payment")
public class Payment implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PaymentID")
    private Integer paymentID;

    @NotNull(message = "Please select: student")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "StudentID", nullable = false)
    private Student student;

    @NotNull(message = "Please select: branch")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BranchID", nullable = false)
    private Branch branch;

    @NotBlank(message = "Fee type is required")
    @Size(max = 12, message = "Fee type can have up to 12 characters")
    @Pattern(regexp = "^(ExamFee|Tuition|LabPackage)$", message = "Fee type is not valid")
    @Column(name = "FeeType", nullable = false, length = 12)
    private String feeType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ApplicationID", nullable = true)
    private ExamApplication application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EnrollmentID", nullable = true)
    private Enrollment enrollment;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0", inclusive = false, message = "Amount is not valid")
    @Column(name = "Amount", nullable = false)
    private BigDecimal amount;

    @NotBlank(message = "Payment method is required")
    @Size(max = 10, message = "Payment method can have up to 10 characters")
    @Pattern(regexp = "^(Cash|DD|Cheque)$", message = "Payment method is not valid")
    @Column(name = "Method", nullable = false, length = 10)
    private String method;

    @Size(max = 50, message = "Reference number can have up to 50 characters")
    @Column(name = "ReferenceNo", nullable = true, length = 50)
    private String referenceNo;

    @Size(max = 100, message = "Bank name can have up to 100 characters")
    @Column(name = "BankName", nullable = true, length = 100)
    private String bankName;

    @Size(max = 255, message = "Payment proof can have up to 255 characters")
    @Column(name = "ProofUrl", nullable = true, length = 255)
    private String proofUrl;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Pending|Confirmed|Rejected)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Pending";

    @Size(max = 255, message = "Rejection reason can have up to 255 characters")
    @Column(name = "RejectReason", nullable = true, length = 255)
    private String rejectReason;

    @Column(name = "SubmittedAt", nullable = false, updatable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ConfirmedBy", nullable = true)
    private AppUser confirmedBy;

    @Column(name = "ConfirmedAt", nullable = true)
    private LocalDateTime confirmedAt;

    @Size(max = 30, message = "Receipt number can have up to 30 characters")
    @Column(name = "ReceiptNo", nullable = true, length = 30)
    private String receiptNo;

    @Column(name = "ReceiptIssuedAt", nullable = true)
    private LocalDateTime receiptIssuedAt;

    public Payment() {}

    public Integer getPaymentID() { return paymentID; }
    public void setPaymentID(Integer paymentID) { this.paymentID = paymentID; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public String getFeeType() { return feeType; }
    public void setFeeType(String feeType) { this.feeType = feeType; }
    public ExamApplication getApplication() { return application; }
    public void setApplication(ExamApplication application) { this.application = application; }
    public Enrollment getEnrollment() { return enrollment; }
    public void setEnrollment(Enrollment enrollment) { this.enrollment = enrollment; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getReferenceNo() { return referenceNo; }
    public void setReferenceNo(String referenceNo) { this.referenceNo = referenceNo; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getProofUrl() { return proofUrl; }
    public void setProofUrl(String proofUrl) { this.proofUrl = proofUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public AppUser getConfirmedBy() { return confirmedBy; }
    public void setConfirmedBy(AppUser confirmedBy) { this.confirmedBy = confirmedBy; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }
    public LocalDateTime getReceiptIssuedAt() { return receiptIssuedAt; }
    public void setReceiptIssuedAt(LocalDateTime receiptIssuedAt) { this.receiptIssuedAt = receiptIssuedAt; }

    @Override public int hashCode() { return Objects.hash(paymentID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Payment x)) return false; return Objects.equals(paymentID, x.paymentID); }
    @Override public String toString() { return "Payment[" + paymentID + "]"; }
}
