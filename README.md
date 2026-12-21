# Symphony IT Courses

**Hệ thống quản lý và thông tin khóa học đào tạo CNTT trực tuyến**: Development of Symphony IT Courses: An Online IT Training Course Information and Management System.

Đồ án môn lập trình Enterprise JavaBeans (Jakarta EE 11), nhóm `cp2596g07_g06`.

---

## 1. Giới thiệu đề tài

**Symphony Limited** là trung tâm đào tạo ngắn hạn (4-6 tháng) về mạng, lập trình Java, SQL Server, Oracle... có nhiều chi nhánh (trụ sở: 01 Lý Tự Trọng, Ninh Kiều, Cần Thơ). Hiện thông tin khóa học, hồ sơ học viên, thi đầu vào, kết quả và học phí đều quản lý thủ công, học viên phải đến trung tâm để đăng ký và tư vấn.

Hệ thống này cung cấp một nền tảng web tập trung gồm:

- **Website công khai** cho khách và học viên: xem môn học, lớp đang mở, học phí, chi nhánh, tin tức, FAQ (song ngữ Việt - Anh), tra cứu kết quả thi và xác minh chứng chỉ.
- **Khu vực làm việc theo vai trò** cho Student, Faculty, Advisor, Admin: mỗi vai trò chỉ thấy đúng những chức năng của mình.

Hai quy trình nghiệp vụ chính:

1. **Quy trình thi**: ngân hàng câu hỏi → đề thi → tổ chức kỳ thi (online / offline) → đăng ký và nộp lệ phí → duyệt đơn, cấp số báo danh → thi (có **thi thích ứng**) → chấm, công bố kết quả, đề xuất cấp độ → phúc khảo.
2. **Quy trình khóa học**: mở lớp (gắn kỳ thi đầu vào) → ghi danh theo cấp độ → đóng học phí → thời khóa biểu, điểm danh, tài liệu, bài tập → thi cuối khóa, nhận xét → đánh giá khóa học → cấp chứng chỉ.

### Công nghệ

| Thành phần       | Công nghệ                                                        |
| ---------------- | ---------------------------------------------------------------- |
| Nền tảng         | Jakarta EE 11, GlassFish 8, JDK 21                               |
| Nghiệp vụ        | EJB 4 (Stateless session bean), CDI                              |
| Truy cập dữ liệu | JPA 3.2 (EclipseLink), Bean Validation                           |
| Giao diện        | Jakarta Faces 4.1 (XHTML), CSS thuần                             |
| Cơ sở dữ liệu    | Microsoft SQL Server (41 bảng, index, ràng buộc, dữ liệu mẫu)    |
| IDE / build      | NetBeans, Ant (Enterprise Application = EJB module + WAR module) |

---

## 2. Các tác nhân (actor)

| Actor       | Mô tả                                                 |
| ----------- | ----------------------------------------------------- |
| **Visitor** | Khách, không cần đăng nhập                            |
| **Student** | Học viên / thí sinh                                   |
| **Faculty** | Giảng viên                                            |
| **Advisor** | Tư vấn viên (đồng thời xác nhận mọi khoản thanh toán) |
| **Admin**   | Quản trị hệ thống                                     |

---

## 3. Chức năng đã thực hiện

Đánh số theo Form 2A (31 use case chính). Ghi chú ngắn chỉ nêu điểm nổi bật.

### 3.1 Hệ thống, nội dung, chi nhánh (UC01 - UC10)

| UC      | Chức năng                                | Ghi chú                                                                                     |
| ------- | ---------------------------------------- | ------------------------------------------------------------------------------------------- |
| UC01    | Đăng ký, xác nhận email                  | Mật khẩu mạnh, mã xác nhận 6 số                                                             |
| UC02    | Đăng nhập, phân quyền, quên mật khẩu     | Chặn truy cập theo vai trò và ma trận quyền, khóa sau 5 lần sai, đổi mã phiên khi đăng nhập, duy trì đăng nhập 30 ngày |
| UC03    | Tài khoản và quyền truy cập              | CRUD người dùng, khóa/mở khóa, hồ sơ cá nhân, ma trận phân quyền, nhật ký hệ thống          |
| UC04    | Hồ sơ sinh viên                          | Tạo/sửa/xóa, thẻ sinh viên QR, thống kê, xuất CSV                                           |
| UC05-07 | Banner, FAQ, Tin tức và trang giới thiệu | Một bảng `ContentItem`, nháp/xuất bản, song ngữ Việt - Anh                                  |
| UC08    | Chi nhánh                                | CRUD và trang liên hệ công khai có bản đồ                                                   |
| UC09    | Yêu cầu tư vấn, đặt lịch tư vấn          | Gán, theo dõi, chuyển thành thí sinh, thống kê chuyển đổi                                   |
| UC10    | Cấu hình hệ thống, sao lưu / khôi phục   | Tham số có kiểm tra giá trị, sao lưu SQL Server                                             |

### 3.2 Môn học, lớp học, học tập (UC11 - UC16)

| UC   | Chức năng                              | Ghi chú                                                                                              |
| ---- | -------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| UC11 | Môn học, cấp độ Basic / Advanced       | Học phí, thời lượng, điểm xếp lớp; duyệt và so sánh môn học công khai                                |
| UC12 | Lớp học                                | Vòng đời Draft → Open → Closed → InProgress → Finished; chỉ mở khi đã gắn kỳ thi đầu vào             |
| UC13 | Ghi danh                               | Giữ chỗ theo cấp độ đề xuất, hạn đóng học phí, giải phóng chỗ quá hạn                                |
| UC14 | Học tập                                | Điểm danh có cảnh báo vắng, **tải tài liệu / bài tập từ máy**, chấm điểm, nhận xét, theo dõi tiến độ |
| UC15 | Kết quả cuối khóa, đánh giá, chứng chỉ | Cấp, cấp lại, thu hồi, tải bản in, **xác minh công khai**                                            |
| UC16 | Báo cáo khóa học                       | Theo vai trò, xuất CSV                                                                               |

### 3.3 Thi, kết quả, xếp lớp (UC17 - UC24)

| UC   | Chức năng          | Ghi chú                                                                                                    |
| ---- | ------------------ | ---------------------------------------------------------------------------------------------------------- |
| UC17 | Ngân hàng câu hỏi  | CRUD, tham số IRT, **nhập từ Excel / CSV** (chọn tệp từ máy)                                               |
| UC18 | Loại bài thi       | Thời lượng, thang điểm, điểm đạt, lệ phí                                                                   |
| UC19 | Đề thi             | Tạo theo cấu trúc (ngẫu nhiên từ ngân hàng), xem trước, sửa, công khai sau thi, sinh viên xem đề và đáp án |
| UC20 | Kỳ thi             | Online / Offline, phiên thi, phòng, giám thị, kiểm tra trùng lịch, **xếp chỗ tự động**, điểm danh bằng QR  |
| UC21 | Đăng ký thi        | Nộp lệ phí, duyệt đơn, cấp số báo danh, phiếu dự thi                                                       |
| UC22 | Thi trực tuyến     | **Thi thích ứng (IRT / CAT)**, giám sát, gia hạn thời gian, xem lại và chỉnh bài tự chấm                   |
| UC23 | Kết quả và xếp lớp | Nhập điểm tay hoặc từ Excel, đề xuất Basic / Advanced, công bố, phúc khảo, tra cứu theo số báo danh        |
| UC24 | Thống kê thi       | Đăng ký, điểm danh, phân bố điểm, xếp lớp, tỷ lệ đạt, độ khó câu hỏi, xuất báo cáo                         |

### 3.4 Giảng viên, cơ sở vật chất, học phí, báo cáo (UC25 - UC31)

| UC   | Chức năng                     | Ghi chú                                                                                           |
| ---- | ----------------------------- | ------------------------------------------------------------------------------------------------- |
| UC25 | Hồ sơ giảng viên              | Môn có thể dạy, lịch sử giảng dạy                                                                 |
| UC26 | Phân công giảng dạy           | Giảng viên, phòng, kiểm tra trùng lịch giảng viên / phòng / thời gian                             |
| UC27 | Phòng học                     | CRUD, tìm phòng trống theo ngày giờ                                                               |
| UC28 | Thời khóa biểu                | Tạo, tạo lại, xóa, dời, hủy buổi; lịch theo vai trò, xuất iCal                                    |
| UC29 | Lab và thư viện               | Khung giờ lab, gói lab, đặt chỗ, check-in QR, thống kê; thư viện: tài nguyên, lượt đến, tra cứu   |
| UC30 | Học phí, thanh toán, biên lai | Tiền mặt / DD / Cheque, Advisor xác nhận, biên lai in được, đối soát hằng ngày, doanh thu         |
| UC31 | Báo cáo tổng hợp              | Phễu tuyển sinh, doanh thu, độ phổ biến lớp, sử dụng phòng và lab, khối lượng giảng dạy, xuất CSV |

### 3.5 Điểm nhấn kỹ thuật

- **Thi thích ứng** (`AdaptiveEngine`): mô hình IRT 3 tham số (a, b, c). Bắt đầu ở độ khó trung bình, sau mỗi câu ước lượng lại năng lực θ bằng **EAP** (Bayes) hoặc **MLE**, chọn câu tiếp theo có **thông tin Fisher** cao nhất, dừng khi đủ số câu tối thiểu và sai số đạt ngưỡng (hoặc chạm số câu tối đa, hết câu, hết giờ). Điểm quy đổi từ θ về thang điểm của loại bài thi.
- **Kiểm tra dữ liệu** ở nhiều lớp: ràng buộc CHECK trong SQL, Bean Validation trên entity, kiểm tra nghiệp vụ trong bean (số không âm, không nhỏ hơn 1; ngày sinh không ở tương lai; ngày kết thúc sau ngày bắt đầu...).
- **Ràng buộc khi xóa**: bản ghi còn được tham chiếu thì bị chặn xóa và báo lý do.
- **Bảo mật**: `AuthFilter` kiểm tra phiên, tài khoản và vai trò ở mỗi request; mật khẩu PBKDF2; chống dò mật khẩu; tải tệp có kiểm tra quyền; nhật ký thao tác nhạy cảm.
- **Tải tệp**: ô chọn tệp từ máy người dùng, kiểm tra loại và dung lượng (tối đa 10 MB), lưu với tên ngẫu nhiên.
- **SQL tối ưu**: index trên mọi khóa ngoại, index lọc cho các cột duy nhất cho phép rỗng, index tìm kiếm cho các truy vấn thường dùng.

### 3.6 Hạn chế đã biết

- Chưa gửi được email (mã xác nhận, mã đặt lại mật khẩu hiện ở bảng `AppUser`; biên lai và nhắc nhở chưa gửi mail).
- Mã QR dùng dịch vụ trực tuyến `api.qrserver.com`.
- Biên lai, chứng chỉ, phiếu dự thi in bằng trình duyệt (chưa xuất PDF phía máy chủ).
- Thi trực tuyến mới chấm câu một lựa chọn.
- Giao diện dùng bố cục chung theo bảng màu của bản thiết kế, chưa khớp từng màn hình.

---

## 4. Cơ sở dữ liệu (class diagram)

CSDL `cp2596g07_g06_symphony` gồm **41 bảng** (40 bảng theo Form 6 và `LoginToken` cho chức năng duy trì đăng nhập), chia 7 nhóm. Ngoài Form 6 có thêm các cột cho thi thích ứng: `Question.IrtA/IrtB/IrtC`, `Exam.IsAdaptive/MinItems/MaxItems/TargetSE/Estimator`, `ExamApplication.Theta/ThetaSE`, `ExamAnswer.SortOrder/ThetaAfter`.

Mỗi sơ đồ chỉ liệt kê khóa chính (PK), khóa ngoại (FK) và các cột trạng thái chính. `||--o{` là quan hệ 1 - nhiều bắt buộc, `|o--o{` là khóa ngoại cho phép rỗng, `||--o|` là quan hệ 1 - 1.

#### D1. Tài khoản, phân quyền và cấu hình

```mermaid
erDiagram
    Branch {
        int BranchID PK
        string Status
    }
    AppUser {
        int UserID PK
        string Role
        int BranchID FK
        string Status
    }
    RolePermission {
        int Role PK
        int FunctionCode PK
    }
    AuditLog {
        int LogID PK
        int UserID FK
    }
    SystemParameter {
        int ParamKey PK
    }
    Branch |o--o{ AppUser : "BranchID"
    AppUser ||--o{ AuditLog : "UserID"
```

#### D2. Sinh viên, giảng viên, nội dung website, tư vấn

```mermaid
erDiagram
    Student {
        int StudentID PK
        int UserID FK
        string Status
    }
    Faculty {
        int FacultyID PK
        int UserID FK
    }
    FacultySubject {
        int FacultyID PK
        int SubjectID PK
    }
    ContentItem {
        int ContentID PK
        string Status
        int CreatedBy FK
    }
    Inquiry {
        int InquiryID PK
        int BranchID FK
        int SubjectID FK
        string Status
        int AssignedTo FK
        int StudentID FK
    }
    CounselingAppointment {
        int AppointmentID PK
        int BranchID FK
        int AdvisorID FK
        int StudentID FK
        string Status
    }
    AppUser ||--o| Student : "UserID"
    AppUser ||--o| Faculty : "UserID"
    Faculty ||--o{ FacultySubject : "FacultyID"
    Subject ||--o{ FacultySubject : "SubjectID"
    AppUser |o--o{ ContentItem : "CreatedBy"
    Branch |o--o{ Inquiry : "BranchID"
    Subject |o--o{ Inquiry : "SubjectID"
    AppUser |o--o{ Inquiry : "AssignedTo"
    Student |o--o{ Inquiry : "StudentID"
    Branch ||--o{ CounselingAppointment : "BranchID"
    AppUser ||--o{ CounselingAppointment : "AdvisorID"
    Student |o--o{ CounselingAppointment : "StudentID"
```

#### D3. Môn học, lớp học, ghi danh

```mermaid
erDiagram
    Subject {
        int SubjectID PK
        string Status
    }
    SubjectLevel {
        int SubjectLevelID PK
        int SubjectID FK
        string Level
    }
    Class {
        int ClassID PK
        int SubjectID FK
        string Level
        int BranchID FK
        string Status
        int FacultyID FK
        int RoomID FK
    }
    Enrollment {
        int EnrollmentID PK
        int StudentID FK
        int ClassID FK
        int ApplicationID FK
        string Status
        int ConfirmedBy FK
    }
    ClassSession {
        int SessionID PK
        int ClassID FK
        int FacultyID FK
        int RoomID FK
        string Status
    }
    Subject ||--o{ SubjectLevel : "SubjectID"
    Subject ||--o{ Class : "SubjectID"
    Branch ||--o{ Class : "BranchID"
    Faculty |o--o{ Class : "FacultyID"
    Room |o--o{ Class : "RoomID"
    Student ||--o{ Enrollment : "StudentID"
    Class ||--o{ Enrollment : "ClassID"
    ExamApplication |o--o{ Enrollment : "ApplicationID"
    AppUser |o--o{ Enrollment : "ConfirmedBy"
    Class ||--o{ ClassSession : "ClassID"
    Faculty |o--o{ ClassSession : "FacultyID"
    Room |o--o{ ClassSession : "RoomID"
```

#### D4. Học tập, nhận xét, đánh giá

```mermaid
erDiagram
    Attendance {
        int AttendanceID PK
        int SessionID FK
        int StudentID FK
        string Status
    }
    LearningMaterial {
        int MaterialID PK
        int ClassID FK
        int UploadedBy FK
    }
    Assignment {
        int AssignmentID PK
        int ClassID FK
        int CreatedBy FK
    }
    AssignmentSubmission {
        int SubmissionID PK
        int AssignmentID FK
        int StudentID FK
    }
    StudentFeedback {
        int FeedbackID PK
        int ClassID FK
        int StudentID FK
        int FacultyID FK
    }
    Evaluation {
        int EvaluationID PK
        int EnrollmentID FK
    }
    ClassSession ||--o{ Attendance : "SessionID"
    Student ||--o{ Attendance : "StudentID"
    Class ||--o{ LearningMaterial : "ClassID"
    Faculty ||--o{ LearningMaterial : "UploadedBy"
    Class ||--o{ Assignment : "ClassID"
    Faculty ||--o{ Assignment : "CreatedBy"
    Assignment ||--o{ AssignmentSubmission : "AssignmentID"
    Student ||--o{ AssignmentSubmission : "StudentID"
    Class ||--o{ StudentFeedback : "ClassID"
    Student ||--o{ StudentFeedback : "StudentID"
    Faculty ||--o{ StudentFeedback : "FacultyID"
    Enrollment ||--o| Evaluation : "EnrollmentID"
```

#### D5. Ngân hàng câu hỏi và đề thi

```mermaid
erDiagram
    Question {
        int QuestionID PK
        int SubjectID FK
        string Difficulty
        string Status
        int CreatedBy FK
    }
    QuestionOption {
        int OptionID PK
        int QuestionID FK
    }
    ExamType {
        int ExamTypeID PK
    }
    ExamPaper {
        int PaperID PK
        int SubjectID FK
        int ExamTypeID FK
        int CreatedBy FK
    }
    ExamPaperQuestion {
        int PaperID PK
        int QuestionID PK
    }
    Subject ||--o{ Question : "SubjectID"
    AppUser |o--o{ Question : "CreatedBy"
    Question ||--o{ QuestionOption : "QuestionID"
    Subject ||--o{ ExamPaper : "SubjectID"
    ExamType ||--o{ ExamPaper : "ExamTypeID"
    AppUser |o--o{ ExamPaper : "CreatedBy"
    ExamPaper ||--o{ ExamPaperQuestion : "PaperID"
    Question ||--o{ ExamPaperQuestion : "QuestionID"
```

#### D6. Kỳ thi, đăng ký thi, kết quả

```mermaid
erDiagram
    Exam {
        int ExamID PK
        int ExamTypeID FK
        int PaperID FK
        int BranchID FK
        string Mode
        string Status
        int CreatedBy FK
    }
    ExamClass {
        int ExamID PK
        int ClassID PK
    }
    ExamSession {
        int ExamSessionID PK
        int ExamID FK
        int RoomID FK
        int InvigilatorID FK
    }
    ExamApplication {
        int ApplicationID PK
        int ExamID FK
        int StudentID FK
        int ClassID FK
        int ExamSessionID FK
        string Status
        int ReviewedBy FK
    }
    ExamAnswer {
        int ApplicationID PK
        int QuestionID PK
    }
    ExamResult {
        int ResultID PK
        int ApplicationID FK
        int EnteredBy FK
    }
    ExamType ||--o{ Exam : "ExamTypeID"
    ExamPaper ||--o{ Exam : "PaperID"
    Branch ||--o{ Exam : "BranchID"
    AppUser |o--o{ Exam : "CreatedBy"
    Exam ||--o{ ExamClass : "ExamID"
    Class ||--o{ ExamClass : "ClassID"
    Exam ||--o{ ExamSession : "ExamID"
    Room |o--o{ ExamSession : "RoomID"
    Faculty |o--o{ ExamSession : "InvigilatorID"
    Exam ||--o{ ExamApplication : "ExamID"
    Student ||--o{ ExamApplication : "StudentID"
    Class |o--o{ ExamApplication : "ClassID"
    ExamSession |o--o{ ExamApplication : "ExamSessionID"
    AppUser |o--o{ ExamApplication : "ReviewedBy"
    ExamApplication ||--o{ ExamAnswer : "ApplicationID"
    Question ||--o{ ExamAnswer : "QuestionID"
    ExamApplication ||--o| ExamResult : "ApplicationID"
    AppUser |o--o{ ExamResult : "EnteredBy"
```

#### D7. Cơ sở vật chất, thư viện, học phí

```mermaid
erDiagram
    Room {
        int RoomID PK
        int BranchID FK
        string Status
    }
    LabSlot {
        int LabSlotID PK
        int RoomID FK
        int SupervisorID FK
        string Status
    }
    LabBooking {
        int BookingID PK
        int LabSlotID FK
        int StudentID FK
        string Status
    }
    LibraryResource {
        int ResourceID PK
        int BranchID FK
        string Status
    }
    LibraryVisit {
        int VisitID PK
        int StudentID FK
        int BranchID FK
        int LoggedBy FK
    }
    Payment {
        int PaymentID PK
        int StudentID FK
        int BranchID FK
        string FeeType
        int ApplicationID FK
        int EnrollmentID FK
        string Status
        int ConfirmedBy FK
    }
    DailyReconciliation {
        int ReconID PK
        int BranchID FK
        int CreatedBy FK
    }
    Branch ||--o{ Room : "BranchID"
    Room ||--o{ LabSlot : "RoomID"
    Faculty |o--o{ LabSlot : "SupervisorID"
    LabSlot ||--o{ LabBooking : "LabSlotID"
    Student ||--o{ LabBooking : "StudentID"
    Branch ||--o{ LibraryResource : "BranchID"
    Student ||--o{ LibraryVisit : "StudentID"
    Branch ||--o{ LibraryVisit : "BranchID"
    AppUser |o--o{ LibraryVisit : "LoggedBy"
    Student ||--o{ Payment : "StudentID"
    Branch ||--o{ Payment : "BranchID"
    ExamApplication |o--o{ Payment : "ApplicationID"
    Enrollment |o--o{ Payment : "EnrollmentID"
    AppUser |o--o{ Payment : "ConfirmedBy"
    Branch ||--o{ DailyReconciliation : "BranchID"
    AppUser |o--o{ DailyReconciliation : "CreatedBy"
```

Các nguyên tắc thiết kế chính:

- `Student` và `Faculty` là bảng hồ sơ, mỗi dòng gắn với một `AppUser`; vai trò là cột của `AppUser`.
- Mỗi lớp có một cấp độ; học phí, thời lượng và điểm xếp lớp nằm ở `SubjectLevel`. Lớp mở đăng ký khi gắn với kỳ thi đầu vào qua `ExamClass`.
- `Payment` là một bảng chung cho lệ phí thi, học phí và gói lab; Advisor xác nhận và bảng này giữ luôn số biên lai.
- Chứng chỉ là các cột của `Enrollment`; FAQ, banner, tin tức đều là dòng của `ContentItem`.
- Báo cáo và thống kê là truy vấn trên các bảng, không có bảng riêng.

---

## 5. Kiến trúc dự án

### 5.1 Sơ đồ tổng thể

```mermaid
flowchart LR
    B[Trình duyệt] -->|HTTP| F[AuthFilter: phiên, vai trò, ma trận quyền]
    subgraph GF[GlassFish 8 - Jakarta EE 11]
        subgraph WAR[Symphony-war - tầng giao diện]
            F --> X[Trang XHTML + Faces]
            F --> S[Servlet: tải tệp, xuất CSV, iCal]
            X --> MB[Managed bean - CDI]
            S --> MB
        end
        subgraph EJB[Symphony-ejb - tầng nghiệp vụ và dữ liệu]
            MB --> FA[Session bean Stateless: Facade]
            MB --> SV[Session bean dịch vụ: báo cáo, lịch, kiểm tra trùng lịch, sao lưu]
            MB --> UT[AdaptiveEngine, PasswordUtil, FileStore, SheetReader]
            FA --> EN[Entity JPA + Bean Validation]
            SV --> FA
        end
        EN --> CP[JDBC pool cp2596g07_g06_connection_pool]
    end
    CP --> DB[(SQL Server: cp2596g07_g06_symphony)]
    MB --> FS[(Thư mục tệp tải lên)]
```

### 5.2 Các tầng

| Tầng           | Thư mục / package                            | Vai trò                                                                          |
| -------------- | -------------------------------------------- | -------------------------------------------------------------------------------- |
| Giao diện      | `Symphony-war/web`                           | Trang `.xhtml`, template chung, CSS; menu hiển thị theo vai trò                  |
| Điều khiển     | `mypack.mbeans`                              | Managed bean (`@Named`): nhận thao tác, kiểm tra nghiệp vụ, gọi facade           |
| Lọc và servlet | `mypack.filter`, `mypack.servlet`            | Kiểm soát truy cập; tải tệp, xuất CSV, xuất iCal                                 |
| Nghiệp vụ      | `mypack.sbeans`, `mypack.util`               | Facade `@Stateless` (CRUD, tìm kiếm, kiểm tra tham chiếu khi xóa) và các dịch vụ |
| Dữ liệu        | `mypack.ebeans`                              | 41 entity JPA tương ứng 41 bảng                                                  |
| Cấu hình       | `persistence.xml`, `glassfish-resources.xml` | Persistence unit `SymphonyPU`, JNDI `cp2596g07_g06_datasource`                   |

### 5.3 Quy trình thi

```mermaid
flowchart LR
    Q[Ngân hàng câu hỏi] --> P[Đề thi] --> E[Kỳ thi + phiên thi + gắn lớp]
    E --> A[Thí sinh đăng ký + nộp lệ phí]
    A --> R[Advisor xác nhận thanh toán, duyệt đơn, cấp số báo danh]
    R --> T{Hình thức}
    T -->|Online| O[Thi trực tuyến / thi thích ứng]
    T -->|Offline| F2[Xếp chỗ, điểm danh QR, nhập điểm]
    O --> K[Kết quả + đề xuất cấp độ]
    F2 --> K
    K --> PB[Công bố kết quả] --> RC[Phúc khảo nếu có]
```

### 5.4 Quy trình khóa học

```mermaid
flowchart LR
    C[Tạo lớp] --> L[Gắn kỳ thi đầu vào, mở đăng ký]
    L --> EN[Ghi danh theo cấp độ đề xuất]
    EN --> PY[Đóng học phí, Advisor xác nhận]
    PY --> TT[Thời khóa biểu]
    TT --> LN[Điểm danh, tài liệu, bài tập, nhận xét]
    LN --> FE[Thi cuối khóa, nhận xét cuối khóa]
    FE --> EV[Đánh giá khóa học] --> CT[Cấp chứng chỉ + xác minh công khai]
```

### 5.5 Cấu trúc thư mục

```
Symphony/
├── README.md                       Tài liệu này
├── HUONG_DAN_CAI_DAT.md            Hướng dẫn cài đặt và tài khoản mẫu
├── database/
│   ├── symphony_db.sql             Bản dùng chung: CSDL, bảng, index, ràng buộc và đầy đủ dữ liệu ban đầu
│   └── symphony_db_goc.sql         Bản gốc đầu tiên, chỉ để xem lại, không cần chạy
├── sample_files/                   Tệp mẫu để thử chức năng tải lên (đọc DOC_TRUOC.txt)
├── Symphony-ejb/
│   └── src/
│       ├── conf/                   persistence.xml, glassfish-resources.xml
│       └── java/mypack/
│           ├── ebeans/             40 entity
│           ├── sbeans/             Facade (AbstractFacade + mỗi entity một facade)
│           └── util/               AdaptiveEngine, PasswordUtil, FileStore, SheetReader,
│                                   AuditService, ScheduleChecker, CalendarService,
│                                   CourseReportService, AnalyticsService, BackupService...
└── Symphony-war/
    ├── src/java/mypack/
    │   ├── mbeans/                 Managed bean (CrudBase, LearningBase và các bean chức năng)
    │   ├── filter/                 AuthFilter
    │   └── servlet/                Download, xuất CSV, iCal
    └── web/
        ├── WEB-INF/web.xml
        ├── resources/css/          symphony.css
        ├── template.xhtml          Khung trang chung (menu theo vai trò)
        ├── *.xhtml                 Trang công khai
        └── admin/ advisor/ faculty/ student/ staff/   Trang theo vai trò
```

Khu vực `staff/` dùng chung cho Admin và Advisor.

### 5.6 Thống kê mã nguồn

40 entity, 41 facade, khoảng 80 managed bean, 6 servlet, 11 lớp tiện ích và dịch vụ, hơn 110 trang XHTML.

---

## 6. Bắt đầu nhanh

**Tạo cơ sở dữ liệu**

1. Nếu máy đã có CSDL `cp2596g07_g06_symphony` cũ thì đổi tên hoặc xóa trước (file SQL không ghi đè lên CSDL đã có bảng).
2. Chạy `database/symphony_db.sql` một lần trong SQL Server Management Studio. Không cần chạy thêm file nào khác.
3. Ngày tháng được tính từ ngày chạy file, nên kỳ thi, lớp học và hạn nộp luôn còn hiệu lực.

**Tài khoản mẫu** (mật khẩu chung `Symphony@123`)

| Vai trò | Tài khoản | Ghi chú |
| ------- | --------- | ------- |
| Admin | `admin1@symphony.edu.vn` | `admin1`, `admin2` |
| Advisor | `advisor6@symphony.edu.vn` | `advisor3` đến `advisor7`, mỗi người một chi nhánh; advisor6 thuộc Cần Thơ |
| Faculty | `faculty8@symphony.edu.vn` | `faculty8` đến `faculty19`; faculty8 dạy Java, faculty10 dạy SQL Server |
| Student | `student60@symphony.edu.vn` | `student20` đến `student139`; student60 đang học lớp C17, student20 đã có chứng chỉ, student139 chưa đăng ký gì |


Xem **[HUONG_DAN_CAI_DAT.md](HUONG_DAN_CAI_DAT.md)** để cài đặt, chạy dự án và dùng các tài khoản mẫu.

## 7. Tài liệu liên quan

Form 1 (Problem Definition), Form 2A (Customer Requirements Specification), Form 6 (Database Design Document), tiêu chuẩn lập trình Java của Trung tâm Công nghệ Phần mềm Đại học Cần Thơ.
