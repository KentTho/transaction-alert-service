# Project 2 Learning Notes

Tài liệu này giúp bạn hiểu Project 2 bằng kiến thức kỹ thuật thật, không chỉ dựa vào vibe coding.

## 1. Project 2 solves what problem?
Core banking (hệ thống ngân hàng lõi) không nên xử lý trực tiếp phần alert/compliance (cảnh báo/tuân thủ) trong luồng giao dịch chính, vì việc đó có thể làm chậm giao dịch.

Transaction Alert Service nhận TransactionEvent (event giao dịch), kiểm tra Idempotency (chống xử lý trùng), chạy Alert Rule (luật cảnh báo), lưu AlertLog (log cảnh báo), và cung cấp REST API (API REST) để xem hoặc acknowledge alert.

## 2. Architecture overview
- Controller Layer (tầng controller): nhận HTTP request, validate input, gọi service, trả response.
- Service Layer (tầng service): chứa business flow chính như xử lý event, kiểm tra idempotency, acknowledge alert.
- Rule Engine (bộ máy luật): tập hợp các Alert Rule để quyết định event nào tạo alert.
- Repository Layer (tầng repository): giao tiếp database qua Spring Data JPA.
- Entity Layer (tầng entity): class Java map với table database.
- DTO Layer (tầng DTO): object dùng để nhận request và trả response, tách khỏi entity.
- Exception Handling (xử lý lỗi): chuyển exception thành ErrorResponse ổn định cho client.
- Database Migration (migration database): Flyway tạo schema database bằng script versioned.

## 3. Main flow
Luồng chính khi gọi `POST /api/v1/test-events/transactions`:

```text
POST TransactionEvent
-> validation
-> idempotency check
-> record processed event
-> evaluate alert rules
-> save alert logs
-> return EventProcessingResponse
```

Nếu gửi lại cùng `eventId`, service trả `alreadyProcessed=true` và không tạo alert mới.

## 4. Important concepts
- `@RestController`: đánh dấu class là REST controller, method trả JSON response.
- `@Valid`: kích hoạt validation annotation như `@NotBlank`, `@NotNull`, `@Positive`.
- `@RequestBody`: đọc JSON body từ HTTP request vào DTO.
- `@RequestParam`: đọc query parameter như `status=OPEN`.
- `@PathVariable`: đọc biến trong URL như `/alerts/{id}`.
- `@Transactional`: đảm bảo nhiều thao tác database trong một flow cùng commit hoặc rollback.
- `JpaRepository`: interface Spring Data JPA cung cấp CRUD và query method.
- `Flyway`: tool chạy migration SQL để tạo hoặc nâng cấp schema database.
- `Idempotency`: kỹ thuật chống xử lý trùng event khi nhận lại cùng `eventId`.
- `BigDecimal`: kiểu số phù hợp cho tiền, tránh lỗi làm tròn của `double`.
- `EnumType.STRING`: lưu enum bằng tên thay vì số thứ tự để database dễ đọc và an toàn hơn.
- `GlobalExceptionHandler`: nơi xử lý lỗi toàn cục, trả ErrorResponse chuẩn.
- `MockMvc`: công cụ test controller mà không cần chạy server thật.
- `Mockito`: công cụ mock service/repository để unit test nhanh và độc lập.

## 5. Bugs/issues encountered and lessons

### Windows target file lock
- Root Cause (nguyên nhân gốc): file trong `target/` có thể bị process Java hoặc IDE giữ lock trên Windows.
- Impact (ảnh hưởng): `mvn clean` có thể thất bại khi không xóa được target.
- Fix/Lesson (cách sửa/bài học): dừng process đang chạy, đóng terminal/app đang giữ file, rồi chạy lại Maven.

### Testcontainers/Docker dependency avoided in default test
- Root Cause (nguyên nhân gốc): default tests không nên yêu cầu Docker vì developer hoặc CI có thể chưa bật Docker.
- Impact (ảnh hưởng): test suite dễ fail không liên quan tới business logic.
- Fix/Lesson (cách sửa/bài học): dùng lightweight Unit Test với JUnit, Mockito, MockMvc; để Testcontainers Integration Test cho sprint sau.

### Duplicate Lombok dependency warning
- Root Cause (nguyên nhân gốc): `pom.xml` có hai dependency `org.projectlombok:lombok`.
- Impact (ảnh hưởng): Maven cảnh báo model không ổn định.
- Fix/Lesson (cách sửa/bài học): giữ một Lombok dependency và annotation processor config rõ ràng.

### EVENT_CONTRACT mismatch with code
- Root Cause (nguyên nhân gốc): tài liệu event còn ghi `TRANSFER` và `Instant`, trong khi code dùng `TRANSFER_OUT`, `TRANSFER_IN`, và `LocalDateTime`.
- Impact (ảnh hưởng): người test API có thể gửi sai enum hoặc sai format thời gian.
- Fix/Lesson (cách sửa/bài học): cập nhật docs theo contract thật của code.

### MethodArgumentTypeMismatchException missing
- Root Cause (nguyên nhân gốc): invalid query/path type như `status=INVALID_STATUS` hoặc `/alerts/abc` chưa có handler riêng.
- Impact (ảnh hưởng): HTTP status có thể là 400 nhưng response body không ổn định.
- Fix/Lesson (cách sửa/bài học): thêm handler để trả ErrorResponse chuẩn.

### Mockito Byte Buddy warning is non-blocking
- Root Cause (nguyên nhân gốc): Mockito tự attach Byte Buddy agent khi chạy test.
- Impact (ảnh hưởng): có warning về future JDK behavior, nhưng hiện tại test vẫn pass.
- Fix/Lesson (cách sửa/bài học): đây là non-blocking warning; có thể cấu hình Mockito Java agent sau nếu cần làm sạch warning.

## 6. What is not implemented yet
- Kafka Consumer (consumer Kafka)
- Testcontainers Integration Test (test tích hợp Testcontainers)
- Auth/JWT (xác thực và phân quyền)
- DLQ/retry (dead letter queue và retry)
- Advanced concurrent duplicate handling (xử lý trùng event đồng thời nâng cao)
- CI/CD (pipeline tự động build/test/deploy)

## 7. How to explain this project in interview
Project này là một Spring Boot REST service dùng để nhận transaction event từ hệ thống banking, kiểm tra idempotency bằng `eventId`, chạy rule engine để phát hiện giao dịch đáng chú ý, lưu alert vào PostgreSQL bằng JPA/Flyway, và expose REST API để compliance team query hoặc acknowledge alert. Em tách rõ Controller Layer, Service Layer, Rule Engine, Repository Layer, DTO, Entity, và Global Exception Handler để code dễ test, dễ mở rộng sang Kafka ở sprint sau.

## 8. Four-day study plan
### Day 1
Hiểu architecture và request flow. Vẽ lại flow từ Controller -> Service -> Rule -> Repository -> Database.

### Day 2
Chạy curl/Postman theo manual guide. Với mỗi response, giải thích field nào đến từ layer nào.

### Day 3
Review code theo layer. Viết ghi chú riêng cho controller, service, rule, repository, DTO, entity, exception handler.

### Day 4
Practice interview Q&A. So sánh Project 2 với Project 1: service boundary, database riêng, event-driven direction, testing strategy.
