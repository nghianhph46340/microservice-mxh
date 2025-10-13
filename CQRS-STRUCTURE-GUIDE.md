# HƯỚNG DẪN CẤU TRÚC CQRS VÀ THỨ TỰ PHÁT TRIỂN API

## 📋 MỤC LỤC
1. [Cấu trúc dự án CQRS](#cấu-trúc-dự-án-cqrs)
2. [Luồng hoạt động CQRS](#luồng-hoạt-động-cqrs)
3. [Thứ tự phát triển API](#thứ-tự-phát-triển-api)
4. [Chi tiết từng thành phần](#chi-tiết-từng-thành-phần)
5. [Ví dụ thực tế từ UserService](#ví-dụ-thực-tế-từ-userservice)

---

## 🏗️ CẤU TRÚC DỰ ÁN CQRS

### Cấu trúc thư mục chuẩn cho mỗi Microservice:

```
service-name/
├── src/main/java/com/example/servicename/
│   ├── command/                          # COMMAND SIDE (Ghi dữ liệu)
│   │   ├── aggregate/                    # Aggregate Root
│   │   │   └── EntityAggregate.java
│   │   ├── command/                      # Commands
│   │   │   ├── EntityCreateCommand.java
│   │   │   ├── EntityUpdateCommand.java
│   │   │   └── EntityDeleteCommand.java
│   │   ├── controller/                   # Command Controllers
│   │   │   └── EntityCommandController.java
│   │   ├── data/                         # Write Model (Entities)
│   │   │   ├── Entity.java
│   │   │   └── EntityRepo.java
│   │   ├── event/                        # Events
│   │   │   ├── EntityCreateEvent.java
│   │   │   ├── EntityUpdateEvent.java
│   │   │   ├── EntityDeleteEvent.java
│   │   │   └── EntityEventHandler.java
│   │   ├── exception/                    # Exception Handlers
│   │   │   └── GlobalExceptionHandler.java
│   │   └── model/                        # Request Models
│   │       └── EntityRequest.java
│   │
│   ├── query/                            # QUERY SIDE (Đọc dữ liệu)
│   │   ├── controller/                   # Query Controllers
│   │   │   └── EntityQueryController.java
│   │   ├── model/                        # Response Models
│   │   │   └── EntityResponseModel.java
│   │   ├── projection/                   # Query Handlers (Projections)
│   │   │   └── EntityProjection.java
│   │   └── queries/                      # Query Objects
│   │       ├── FindEntityQuery.java
│   │       └── FindAllEntitiesQuery.java
│   │
│   └── ServiceApplication.java           # Main Application
│
└── src/main/resources/
    └── application.properties            # Configuration
```

---

## 🔄 LUỒNG HOẠT ĐỘNG CQRS

### **COMMAND SIDE (Ghi dữ liệu)**
```
Client Request
    ↓
CommandController (REST API)
    ↓
Command (CreateCommand/UpdateCommand/DeleteCommand)
    ↓
CommandGateway.send(command)
    ↓
Aggregate (@CommandHandler)
    ↓
Validation & Business Logic
    ↓
AggregateLifecycle.apply(event)
    ↓
Event (CreateEvent/UpdateEvent/DeleteEvent)
    ↓
EventHandler (@EventHandler)
    ↓
Save to Write Database (JPA Repository)
```

### **QUERY SIDE (Đọc dữ liệu)**
```
Client Request
    ↓
QueryController (REST API)
    ↓
Query (FindEntityQuery/FindAllQuery)
    ↓
QueryGateway.query(query)
    ↓
Projection (@QueryHandler)
    ↓
Read from Read Database (JPA Repository)
    ↓
Return ResponseModel
```

---

## 📝 THỨ TỰ PHÁT TRIỂN API

### **BƯỚC 1: Chuẩn bị cơ sở dữ liệu**

#### 1.1. Tạo Entity (Write Model)
**File:** `command/data/Entity.java`

```java
@Entity
@Table(name = "entities")
@Data
public class Entity {
    @Id
    private String id;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

#### 1.2. Tạo Repository
**File:** `command/data/EntityRepo.java`

```java
@Repository
public interface EntityRepo extends JpaRepository<Entity, String> {
    Optional<Entity> findByName(String name);
}
```

---

### **BƯỚC 2: Xây dựng COMMAND SIDE**

#### 2.1. Tạo Request Model
**File:** `command/model/EntityRequest.java`

```java
@Data
@Builder
public class EntityRequest {
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

#### 2.2. Tạo Commands
**File:** `command/command/EntityCreateCommand.java`

```java
@Data
@Builder
public class EntityCreateCommand {
    @TargetAggregateIdentifier
    private String id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**File:** `command/command/EntityUpdateCommand.java`

```java
@Data
@Builder
public class EntityUpdateCommand {
    @TargetAggregateIdentifier
    private String id;
    private String name;
    private String description;
    private LocalDateTime updatedAt;
}
```

**File:** `command/command/EntityDeleteCommand.java`

```java
@Data
@Builder
public class EntityDeleteCommand {
    @TargetAggregateIdentifier
    private String id;
}
```

#### 2.3. Tạo Events
**File:** `command/event/EntityCreateEvent.java`

```java
@Data
@Builder
public class EntityCreateEvent {
    private String id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**File:** `command/event/EntityUpdateEvent.java`

```java
@Data
@Builder
public class EntityUpdateEvent {
    private String id;
    private String name;
    private String description;
    private LocalDateTime updatedAt;
}
```

**File:** `command/event/EntityDeleteEvent.java`

```java
@Data
@Builder
public class EntityDeleteEvent {
    private String id;
}
```

#### 2.4. Tạo Aggregate
**File:** `command/aggregate/EntityAggregate.java`

```java
@Aggregate
public class EntityAggregate {
    
    @AggregateIdentifier
    private String id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public EntityAggregate() {
        // Constructor mặc định cho Axon
    }
    
    // CREATE Command Handler
    @CommandHandler
    public EntityAggregate(EntityCreateCommand command) {
        // Validation
        if (command.getName() == null || command.getName().isBlank()) {
            throw new IllegalArgumentException("Name không được để trống");
        }
        
        // Tạo event
        EntityCreateEvent event = EntityCreateEvent.builder()
                .id(command.getId())
                .name(command.getName())
                .description(command.getDescription())
                .createdAt(command.getCreatedAt())
                .updatedAt(command.getUpdatedAt())
                .build();
                
        AggregateLifecycle.apply(event);
    }
    
    // UPDATE Command Handler
    @CommandHandler
    public void handle(EntityUpdateCommand command) {
        // Validation
        if (command.getId() == null || command.getId().isBlank()) {
            throw new IllegalArgumentException("ID không được để trống");
        }
        
        // Tạo event
        EntityUpdateEvent event = EntityUpdateEvent.builder()
                .id(command.getId())
                .name(command.getName())
                .description(command.getDescription())
                .updatedAt(command.getUpdatedAt())
                .build();
                
        AggregateLifecycle.apply(event);
    }
    
    // DELETE Command Handler
    @CommandHandler
    public void handle(EntityDeleteCommand command) {
        EntityDeleteEvent event = EntityDeleteEvent.builder()
                .id(command.getId())
                .build();
                
        AggregateLifecycle.apply(event);
    }
    
    // Event Sourcing Handlers
    @EventSourcingHandler
    public void on(EntityCreateEvent event) {
        this.id = event.getId();
        this.name = event.getName();
        this.description = event.getDescription();
        this.createdAt = event.getCreatedAt();
        this.updatedAt = event.getUpdatedAt();
    }
    
    @EventSourcingHandler
    public void on(EntityUpdateEvent event) {
        this.id = event.getId();
        if (event.getName() != null) this.name = event.getName();
        if (event.getDescription() != null) this.description = event.getDescription();
        this.updatedAt = event.getUpdatedAt();
    }
    
    @EventSourcingHandler
    public void on(EntityDeleteEvent event) {
        this.id = event.getId();
    }
}
```

#### 2.5. Tạo Event Handler
**File:** `command/event/EntityEventHandler.java`

```java
@Service
public class EntityEventHandler {
    private static final Logger logger = LoggerFactory.getLogger(EntityEventHandler.class);
    
    @Autowired
    private EntityRepo entityRepo;
    
    @EventHandler
    public void on(EntityCreateEvent event) {
        logger.info("Xử lý EntityCreateEvent cho ID: {}", event.getId());
        
        Entity entity = new Entity();
        entity.setId(event.getId());
        entity.setName(event.getName());
        entity.setDescription(event.getDescription());
        entity.setCreatedAt(event.getCreatedAt());
        entity.setUpdatedAt(event.getUpdatedAt());
        
        entityRepo.save(entity);
        logger.info("Đã lưu entity với ID: {}", event.getId());
    }
    
    @EventHandler
    public void on(EntityUpdateEvent event) {
        logger.info("Xử lý EntityUpdateEvent cho ID: {}", event.getId());
        
        Entity entity = entityRepo.findById(event.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy entity với ID: " + event.getId()));
        
        if (event.getName() != null) entity.setName(event.getName());
        if (event.getDescription() != null) entity.setDescription(event.getDescription());
        entity.setUpdatedAt(event.getUpdatedAt());
        
        entityRepo.save(entity);
        logger.info("Đã cập nhật entity với ID: {}", event.getId());
    }
    
    @EventHandler
    public void on(EntityDeleteEvent event) {
        logger.info("Xử lý EntityDeleteEvent cho ID: {}", event.getId());
        
        entityRepo.deleteById(event.getId());
        logger.info("Đã xóa entity với ID: {}", event.getId());
    }
}
```

#### 2.6. Tạo Command Controller
**File:** `command/controller/EntityCommandController.java`

```java
@RestController
@RequestMapping("/api/v1/entities")
public class EntityCommandController {
    private static final Logger logger = LoggerFactory.getLogger(EntityCommandController.class);
    
    @Autowired
    private CommandGateway commandGateway;
    
    @Autowired
    private EntityRepo entityRepo;
    
    // CREATE API
    @PostMapping
    public CompletableFuture<String> createEntity(@RequestBody EntityRequest request) {
        logger.info("Nhận request tạo entity: {}", request.getName());
        
        // Validation
        if (entityRepo.findByName(request.getName()).isPresent()) {
            return CompletableFuture.completedFuture("Lỗi: Tên đã tồn tại");
        }
        
        EntityCreateCommand command = EntityCreateCommand.builder()
                .id(UUID.randomUUID().toString())
                .name(request.getName())
                .description(request.getDescription())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return commandGateway.send(command);
    }
    
    // UPDATE API
    @PutMapping("/{id}")
    public CompletableFuture<String> updateEntity(
            @PathVariable String id, 
            @RequestBody EntityRequest request) {
        logger.info("Nhận request cập nhật entity ID: {}", id);
        
        // Kiểm tra tồn tại
        if (!entityRepo.existsById(id)) {
            return CompletableFuture.completedFuture("Lỗi: Không tìm thấy entity với ID: " + id);
        }
        
        EntityUpdateCommand command = EntityUpdateCommand.builder()
                .id(id)
                .name(request.getName())
                .description(request.getDescription())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return commandGateway.send(command);
    }
    
    // DELETE API
    @DeleteMapping("/{id}")
    public CompletableFuture<String> deleteEntity(@PathVariable String id) {
        logger.info("Nhận request xóa entity ID: {}", id);
        
        // Kiểm tra tồn tại
        if (!entityRepo.existsById(id)) {
            return CompletableFuture.completedFuture("Lỗi: Không tìm thấy entity với ID: " + id);
        }
        
        EntityDeleteCommand command = EntityDeleteCommand.builder()
                .id(id)
                .build();
        
        return commandGateway.send(command);
    }
}
```

#### 2.7. Tạo Global Exception Handler
**File:** `command/exception/GlobalExceptionHandler.java`

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
        logger.error("Validation error: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGenericException(Exception ex) {
        logger.error("Unexpected error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Đã xảy ra lỗi: " + ex.getMessage());
    }
}
```

---

### **BƯỚC 3: Xây dựng QUERY SIDE**

#### 3.1. Tạo Response Model
**File:** `query/model/EntityResponseModel.java`

```java
@Data
@Builder
public class EntityResponseModel {
    private String id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

#### 3.2. Tạo Query Objects
**File:** `query/queries/FindEntityQuery.java`

```java
@Data
@AllArgsConstructor
public class FindEntityQuery {
    private String id;
}
```

**File:** `query/queries/FindAllEntitiesQuery.java`

```java
@Data
@AllArgsConstructor
public class FindAllEntitiesQuery {
    // Có thể thêm pagination parameters
    private int page;
    private int size;
}
```

#### 3.3. Tạo Projection (Query Handler)
**File:** `query/projection/EntityProjection.java`

```java
@Service
public class EntityProjection {
    private static final Logger logger = LoggerFactory.getLogger(EntityProjection.class);
    
    @Autowired
    private EntityRepo entityRepo;
    
    @QueryHandler
    public EntityResponseModel handle(FindEntityQuery query) {
        logger.info("Xử lý FindEntityQuery cho ID: {}", query.getId());
        
        Entity entity = entityRepo.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy entity với ID: " + query.getId()));
        
        return EntityResponseModel.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
    
    @QueryHandler
    public List<EntityResponseModel> handle(FindAllEntitiesQuery query) {
        logger.info("Xử lý FindAllEntitiesQuery");
        
        List<Entity> entities = entityRepo.findAll();
        
        return entities.stream()
                .map(entity -> EntityResponseModel.builder()
                        .id(entity.getId())
                        .name(entity.getName())
                        .description(entity.getDescription())
                        .createdAt(entity.getCreatedAt())
                        .updatedAt(entity.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());
    }
}
```

#### 3.4. Tạo Query Controller
**File:** `query/controller/EntityQueryController.java`

```java
@RestController
@RequestMapping("/api/v1/entities")
public class EntityQueryController {
    private static final Logger logger = LoggerFactory.getLogger(EntityQueryController.class);
    
    @Autowired
    private QueryGateway queryGateway;
    
    // GET BY ID
    @GetMapping("/{id}")
    public EntityResponseModel getEntityById(@PathVariable String id) {
        logger.info("Nhận request lấy entity ID: {}", id);
        
        FindEntityQuery query = new FindEntityQuery(id);
        return queryGateway.query(query, ResponseTypes.instanceOf(EntityResponseModel.class)).join();
    }
    
    // GET ALL
    @GetMapping
    public List<EntityResponseModel> getAllEntities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        logger.info("Nhận request lấy tất cả entities");
        
        FindAllEntitiesQuery query = new FindAllEntitiesQuery(page, size);
        return queryGateway.query(query, ResponseTypes.multipleInstancesOf(EntityResponseModel.class)).join();
    }
}
```

---

### **BƯỚC 4: Cấu hình Application**

#### 4.1. application.properties
```properties
# Server Configuration
server.port=8081
spring.application.name=entity-service

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/entity_db
spring.datasource.username=root
spring.datasource.password=password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Axon Configuration
axon.axonserver.servers=localhost:8124
axon.serializer.general=jackson
axon.serializer.events=jackson
axon.serializer.messages=jackson

# Logging
logging.level.com.example=DEBUG
logging.level.org.axonframework=DEBUG
```

#### 4.2. pom.xml (Dependencies cần thiết)
```xml
<dependencies>
    <!-- Spring Boot Starter -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- Axon Framework -->
    <dependency>
        <groupId>org.axonframework</groupId>
        <artifactId>axon-spring-boot-starter</artifactId>
        <version>4.9.1</version>
    </dependency>
    
    <!-- MySQL Driver -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

---

## 🎯 VÍ DỤ THỰC TẾ TỪ USERSERVICE

### Cấu trúc UserService hiện tại:

```
userservice/
├── command/
│   ├── aggregate/UsersAggregate.java          ✅ Đã có
│   ├── command/
│   │   ├── UsersCreateCommand.java            ✅ Đã có
│   │   ├── UsersUpdateCommand.java            ✅ Đã có
│   │   └── UsersDeleteCommand.java            ✅ Đã có
│   ├── controller/UserCommandController.java  ✅ Đã có
│   ├── data/
│   │   ├── Users.java                         ✅ Đã có
│   │   ├── UsersRepo.java                     ✅ Đã có
│   │   ├── UsersRelationship.java             ✅ Đã có
│   │   └── UsersRelationshipRepo.java         ✅ Đã có
│   ├── event/
│   │   ├── UsersCreateEvent.java              ✅ Đã có
│   │   ├── UsersUpdateEvent.java              ✅ Đã có
│   │   ├── UsersDeleteEvent.java              ✅ Đã có
│   │   └── UsersEventHandler.java             ✅ Đã có
│   ├── exception/GlobalExceptionHandler.java  ✅ Đã có
│   └── model/UsersRequest.java                ✅ Đã có
│
└── query/
    ├── controller/UserQueryController.java    ✅ Đã có (cần mở rộng)
    ├── model/UserResponseModel.java           ✅ Đã có
    ├── projection/                            ❌ CẦN TẠO
    │   └── UserProjection.java
    └── queries/
        ├── FindUserQuery.java                 ✅ Đã có
        └── FindAllUsersQuery.java             ❌ CẦN TẠO
```

### API endpoints đã có trong UserService:

#### Command APIs (Ghi dữ liệu):
- ✅ `POST /api/v1/users/add` - Tạo user mới
- ✅ `PUT /api/v1/users/update/{id}` - Cập nhật user
- ✅ `DELETE /api/v1/users/delete/{id}` - Xóa user

#### Query APIs (Đọc dữ liệu):
- ✅ `GET /users/{userId}` - Lấy thông tin user theo ID
- ❌ `GET /users` - Lấy danh sách tất cả users (CẦN BỔ SUNG)
- ❌ `GET /users/search?username=xxx` - Tìm kiếm user (CẦN BỔ SUNG)

---

## 📊 THỨ TỰ PHÁT TRIỂN API CHO MỘT ENTITY MỚI

### **Checklist phát triển tuần tự:**

#### ☑️ Phase 1: Chuẩn bị (Setup)
1. ✅ Tạo Entity class trong `command/data/`
2. ✅ Tạo Repository interface trong `command/data/`
3. ✅ Tạo Request Model trong `command/model/`
4. ✅ Tạo Response Model trong `query/model/`

#### ☑️ Phase 2: Command Side (Ghi)
5. ✅ Tạo CreateCommand trong `command/command/`
6. ✅ Tạo UpdateCommand trong `command/command/`
7. ✅ Tạo DeleteCommand trong `command/command/`
8. ✅ Tạo CreateEvent trong `command/event/`
9. ✅ Tạo UpdateEvent trong `command/event/`
10. ✅ Tạo DeleteEvent trong `command/event/`
11. ✅ Tạo Aggregate với @CommandHandler trong `command/aggregate/`
12. ✅ Tạo EventHandler với @EventHandler trong `command/event/`
13. ✅ Tạo CommandController với REST endpoints trong `command/controller/`

#### ☑️ Phase 3: Query Side (Đọc)
14. ✅ Tạo FindByIdQuery trong `query/queries/`
15. ✅ Tạo FindAllQuery trong `query/queries/`
16. ✅ Tạo Projection với @QueryHandler trong `query/projection/`
17. ✅ Tạo QueryController với REST endpoints trong `query/controller/`

#### ☑️ Phase 4: Testing & Exception Handling
18. ✅ Tạo GlobalExceptionHandler trong `command/exception/`
19. ✅ Test CREATE API
20. ✅ Test UPDATE API
21. ✅ Test DELETE API
22. ✅ Test GET BY ID API
23. ✅ Test GET ALL API

---

## 🚀 HƯỚNG DẪN PHÁT TRIỂN POSTSSERVICE

Dựa trên cấu trúc UserService, đây là thứ tự phát triển cho PostsService:

### Bước 1: Tạo Entity và Repository
```java
// command/data/Post.java
@Entity
@Table(name = "posts")
@Data
public class Post {
    @Id
    private String id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    private String media_url;
    private String media_type;
    private int likes_count;
    private int comments_count;
    private int shares_count;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

// command/data/PostRepo.java
@Repository
public interface PostRepo extends JpaRepository<Post, String> {
    List<Post> findByUserId(String userId);
}
```

### Bước 2: Tạo Commands
```java
// command/command/PostCreateCommand.java
// command/command/PostUpdateCommand.java
// command/command/PostDeleteCommand.java
```

### Bước 3: Tạo Events
```java
// command/event/PostCreateEvent.java
// command/event/PostUpdateEvent.java
// command/event/PostDeleteEvent.java
```

### Bước 4: Tạo Aggregate
```java
// command/aggregate/PostAggregate.java
```

### Bước 5: Tạo EventHandler
```java
// command/event/PostEventHandler.java
```

### Bước 6: Tạo CommandController
```java
// command/controller/PostCommandController.java
```

### Bước 7: Tạo Query Side
```java
// query/queries/FindPostQuery.java
// query/queries/FindAllPostsQuery.java
// query/queries/FindPostsByUserQuery.java
// query/projection/PostProjection.java
// query/controller/PostQueryController.java
```

---

## 💡 BEST PRACTICES

### 1. Naming Convention
- **Command**: `[Entity][Action]Command` (VD: `UserCreateCommand`)
- **Event**: `[Entity][Action]Event` (VD: `UserCreatedEvent`)
- **Query**: `Find[Entity]Query` hoặc `FindAll[Entities]Query`
- **Aggregate**: `[Entity]Aggregate`
- **Controller**: `[Entity]CommandController` / `[Entity]QueryController`

### 2. Validation
- Validate trong Aggregate trước khi apply event
- Validate trong Controller trước khi gửi command
- Sử dụng Bean Validation annotations

### 3. Error Handling
- Sử dụng GlobalExceptionHandler
- Log đầy đủ với SLF4J
- Trả về message rõ ràng cho client

### 4. Transaction Management
- Event Handler tự động có transaction
- Sử dụng @Transactional khi cần

### 5. Testing
- Test từng layer riêng biệt
- Test integration giữa Command và Query side
- Test với Axon Test Fixtures

---

## 📚 TÀI LIỆU THAM KHẢO

- Axon Framework Documentation: https://docs.axoniq.io/
- CQRS Pattern: https://martinfowler.com/bliki/CQRS.html
- Event Sourcing: https://martinfowler.com/eaaDev/EventSourcing.html

---

**Lưu ý:** Tài liệu này được tạo dựa trên cấu trúc thực tế của dự án UserService. Áp dụng tương tự cho các microservices khác.
