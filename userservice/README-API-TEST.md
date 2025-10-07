# User Service API Testing Guide

## 📁 Files được tạo:
- `api-test.http` - Basic API tests
- `api-test-advanced.http` - Advanced test scenarios
- `README-API-TEST.md` - Hướng dẫn này

## 🚀 Cách sử dụng REST Client:

### 1. **Trong VS Code:**
- Cài extension: **REST Client** by Huachao Mao
- Mở file `.http` 
- Click vào **"Send Request"** phía trên mỗi request
- Xem kết quả ở panel bên phải

### 2. **Trong IntelliJ IDEA:**
- IntelliJ có built-in HTTP Client
- Mở file `.http`
- Click vào icon ▶️ bên cạnh mỗi request

### 3. **Trong các editor khác:**
- Sử dụng curl commands (có thể convert từ .http)
- Hoặc import vào Postman/Insomnia

## 📋 Test Scenarios:

### **Basic Tests (api-test.http):**
1. ✅ Health check endpoint
2. ✅ Create user (success cases)
3. ❌ Create user (duplicate username/email)
4. ✅ Update user (success cases)
5. ❌ Update user (validation errors)
6. ��� Delete user
7. ❌ Delete non-existent user

### **Advanced Tests (api-test-advanced.http):**
1. 🔄 Bulk operations
2. 🌐 Unicode & special characters
3. 📝 Partial updates
4. 🔤 Long strings & edge cases
5. ⚡ Concurrent operations
6. 📅 DateTime formats
7. ✅❌ Boolean value tests

## 🔧 Trước khi test:

### 1. **Khởi động services:**
```bash
# Khởi động Axon Server
java -jar axonserver.jar

# Khởi động SQL Server
# Đảm bảo database UserDB đã tồn tại

# Khởi động User Service
cd userservice
./mvnw spring-boot:run
```

### 2. **Kiểm tra endpoints:**
- User Service: http://localhost:9001
- Health check: http://localhost:9001/api/v1/users/getAll

## 📊 Expected Results:

### ✅ **Success Cases:**
```json
{
  "success": true,
  "data": "...",
  "timestamp": 1642234567890
}
```

### ❌ **Error Cases:**
```json
{
  "success": false,
  "error": "Validation Error",
  "message": "Username cannot be empty",
  "timestamp": 1642234567890
}
```

## 🔍 Debugging Tips:

### 1. **Check Logs:**
```bash
# User Service logs
tail -f userservice/logs/application.log

# Axon Server logs
tail -f axonserver/logs/axonserver.log
```

### 2. **Database Check:**
```sql
-- Kiểm tra users table
SELECT * FROM UserDB.dbo.users;

-- Kiểm tra Axon events
SELECT * FROM UserDB.dbo.domain_event_entry;
```

### 3. **Common Issues:**
- ❌ Port 9001 already in use → Kill process hoặc đổi port
- ❌ Database connection failed → Check SQL Server
- ❌ Axon Server not running → Start axonserver.jar
- ❌ 404 Not Found → Check service URL và port

## 📝 Test Workflow:

### **Recommended Order:**
1. **Health Check** - Test basic connectivity
2. **Create Users** - Test basic CRUD
3. **Validation Tests** - Test error handling
4. **Update Operations** - Test partial updates
5. **Delete Operations** - Test cleanup
6. **Advanced Scenarios** - Test edge cases

### **Variables to Replace:**
- `{user_id}` - Replace với actual user ID từ create response
- `{timestamp}` - Replace với current timestamp nếu cần

## 🎯 Performance Testing:

### **Load Testing:**
- Chạy multiple requests đồng thời
- Monitor response times
- Check database connections
- Watch memory usage

### **Stress Testing:**
- Bulk create 100+ users
- Concurrent updates
- Large payload sizes
- Long-running operations

## 🔐 Security Testing:

### **Input Validation:**
- SQL injection attempts
- XSS payloads
- Invalid data types
- Boundary value testing

### **Authentication (Future):**
- JWT token validation
- Role-based access
- Session management
- Rate limiting

---

**Happy Testing! 🚀**

Nếu gặp vấn đề gì, check logs và database trước. Hầu hết lỗi đều liên quan đến:
1. Service chưa start
2. Database connection
3. Axon Server chưa chạy
4. Port conflicts