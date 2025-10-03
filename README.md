# Spring Boot Oracle Demo

Spring Boot 3.5.5 + Oracle 21c + JPA + Lombok 專案範本

## 技術棧

- **Java**: 17
- **Spring Boot**: 3.5.5
- **Database**: Oracle XE 21c
- **JPA/Hibernate**: Spring Data JPA
- **Lombok**: 自動生成 getter/setter 等樣板程式碼
- **Connection Pool**: HikariCP

## Lombok 配置

### IDE 設定

#### IntelliJ IDEA
1. 安裝 Lombok Plugin:
   - `Settings` → `Plugins` → 搜尋 "Lombok" → 安裝
2. 啟用 Annotation Processing:
   - `Settings` → `Build, Execution, Deployment` → `Compiler` → `Annotation Processors`
   - 勾選 "Enable annotation processing"

#### VS Code
1. 安裝 Extension Pack for Java
2. 安裝 Lombok Annotations Support for VS Code

#### Eclipse
1. 下載 lombok.jar: https://projectlombok.org/download
2. 執行 `java -jar lombok.jar`
3. 選擇 Eclipse 安裝目錄並安裝

### Lombok 常用註解

- `@Data`: 生成 getter/setter/toString/equals/hashCode
- `@NoArgsConstructor`: 無參數建構子
- `@AllArgsConstructor`: 全參數建構子
- `@RequiredArgsConstructor`: final 欄位建構子
- `@Builder`: Builder 模式
- `@Slf4j`: 自動注入 logger

## 編譯和運行

```bash
# 設定 JAVA_HOME 為 Java 17
export JAVA_HOME=/usr/libexec/java_home -v 17

# 編譯
mvn clean package -DskipTests

# 運行
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

## API 端點

- GET `/api/users` - 取得所有使用者
- GET `/api/users/{id}` - 根據 ID 取得使用者
- GET `/api/users/username/{username}` - 根據使用者名稱取得使用者
- GET `/api/users/email/{email}` - 根據 Email 取得使用者
- POST `/api/users` - 建立新使用者
- PUT `/api/users/{id}` - 更新使用者
- DELETE `/api/users/{id}` - 刪除使用者
- GET `/api/users/entity-manager` - 使用 EntityManager 取得所有使用者
