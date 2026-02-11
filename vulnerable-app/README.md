# Vulnerable Maven Demo Application
## For SAST & SCA Security Scanning Demonstrations

> ⚠️ **WARNING:** This application is **intentionally vulnerable**. It is designed **ONLY** for security testing, SAST/SCA scanning demonstrations, and security training. **Never deploy to production.**

---

## 📦 Build Instructions

### Prerequisites
- Java 11+ (Java 17/21 also works)
- Apache Maven 3.6+

### Build Commands
```bash
# Clone/extract the project
cd vulnerable-app

# Build without tests (recommended for demo)
mvn clean package -DskipTests

# Build with all tests
mvn clean package

# Run the application
java -jar target/vulnerable-app-1.0-SNAPSHOT.jar

# Or with Spring Boot plugin
mvn spring-boot:run
```

### Application starts at: `http://localhost:8080`

---

## 🔴 Vulnerability Index

### 1. SQL Injection (CWE-89)

| File | Line | Description | Attack Payload |
|------|------|-------------|----------------|
| `UserService.java` | `findUserByUsernameUnsafe()` | String concatenation in SQL | `admin' OR '1'='1` |
| `UserService.java` | `authenticateUser()` | Login bypass via SQLi | `admin'--` |
| `UserService.java` | `searchUsers()` | LIKE clause injection | `%' UNION SELECT * FROM users--` |
| `UserService.java` | `deleteUserUnsafe()` | DELETE injection | `'; DROP TABLE users;--` |
| `ProductService.java` | `searchProductsByCategory()` | Category parameter SQLi | `'; DROP TABLE products;--` |
| `ProductService.java` | `searchProductsByName()` | Name LIKE injection | `%' UNION SELECT ...--` |

**Test endpoints:**
```
GET  /api/users/search?username=admin' OR '1'='1
POST /api/users/login  {"username":"admin'--","password":"anything"}
GET  /api/products/search?category='; DROP TABLE products;--
```

---

### 2. Cross-Site Scripting (XSS) (CWE-79)

| File | Type | Description | Attack Payload |
|------|------|-------------|----------------|
| `search.html` | Reflected XSS | `th:utext` renders raw HTML | `<script>alert(document.cookie)</script>` |
| `comment.html` | Reflected XSS | `th:utext` + `innerHTML` | `<img src=x onerror=alert('XSS')>` |
| `debug.html` | Reflected XSS | Debug parameter rendered raw | `<svg onload=alert(1)>` |
| `search.html` | DOM-based XSS | `innerHTML` with URL param | `<img src=x onerror=alert(1)>` |
| `ProductController.java` | Reflected XSS | Input reflected in JSON response | `<script>alert(1)</script>` |

**Test endpoints:**
```
GET /search?q=<script>alert(document.cookie)</script>
GET /comment?text=<img src=x onerror="alert('XSS')">
GET /api/products/find?name=<script>alert(1)</script>
GET /debug?info=<svg onload=alert(document.domain)>
```

---

### 3. Sensitive Information Disclosure (CWE-200 / CWE-312)

| File | Description |
|------|-------------|
| `VulnerableUtils.java` | Hardcoded: DB password, AWS keys, JWT secret, Stripe key, SMTP password |
| `application.properties` | Hardcoded credentials, secrets, API keys in config file |
| `DataInitializer.java` | Seeds DB with plain-text passwords, SSNs, credit card numbers |
| `User.java` | SSN and credit card stored unencrypted in DB columns |
| `UserController.java` | Returns passwords, SSNs, CC numbers in API responses |
| `UserService.java` | Logs plain-text passwords via Log4j |
| `AdminController.java` | `/admin/config` exposes ALL secrets via unauthenticated endpoint |
| `AdminController.java` | `/admin/env` exposes all environment variables |
| `WebController.java` | `/debug` exposes JVM properties, env vars |

---

### 4. Security Misconfiguration (CWE-16 / CWE-732)

| File | Description |
|------|-------------|
| `SecurityConfig.java` | CORS wildcard (`*`) - all origins, all methods, all headers |
| `SecurityConfig.java` | No Spring Security - zero authentication on all endpoints |
| `application.properties` | H2 console enabled with `web-allow-others=true` |
| `application.properties` | ALL Actuator endpoints exposed (`management.endpoints.web.exposure.include=*`) |
| `application.properties` | Shutdown endpoint enabled remotely |
| `application.properties` | Full stack traces in error responses |
| `application.properties` | DEBUG logging level (leaks sensitive info) |
| `AdminController.java` | Admin endpoints accessible without any authentication |
| `UserController.java` | Response headers expose server version (`X-Powered-By`) |
| `index.html` | No Content-Security-Policy, no X-Frame-Options |

---

## 📦 Vulnerable Dependencies (SCA Targets)

| Package | Version | CVE | Severity | Description |
|---------|---------|-----|----------|-------------|
| `log4j-core` | **2.14.1** | **CVE-2021-44228** | 🔴 CRITICAL 10.0 | **Log4Shell** - Remote Code Execution via JNDI |
| `log4j-core` | **2.14.1** | **CVE-2021-45046** | 🔴 CRITICAL 9.0 | Log4Shell bypass via Thread Context |
| `commons-text` | **1.9** | **CVE-2022-42889** | 🔴 CRITICAL 9.8 | **Text4Shell** - RCE via StringSubstitutor |
| `jackson-databind` | **2.9.8** | CVE-2019-14379 | 🔴 HIGH | Unsafe deserialization via default typing |
| `jackson-databind` | **2.9.8** | CVE-2019-17267 | 🔴 HIGH | Polymorphic type handling RCE |
| `snakeyaml` | **1.29** | **CVE-2022-25857** | 🔴 HIGH 7.5 | Denial of Service via billion laughs |
| `snakeyaml` | **1.29** | CVE-2022-38752 | 🟡 MEDIUM | Stack overflow DoS |
| `spring-boot` | **2.6.0** | CVE-2022-22965 | 🔴 CRITICAL 9.8 | **Spring4Shell** - RCE via DataBinder |
| `spring-boot` | **2.6.0** | CVE-2022-22950 | 🟡 MEDIUM | Spring Expression DoS |
| `h2` | *(managed)* | CVE-2022-23221 | 🔴 CRITICAL 9.8 | Remote Code Execution via JDBC URL |

---

## 🌐 All Exposed Endpoints

### REST API (No Authentication)
```
GET  /api/users/all              # All users + passwords + SSNs
GET  /api/users/search?username= # SQL Injection
POST /api/users/login            # SQL Injection auth bypass
GET  /api/users/{id}             # User by ID (full data)
POST /api/users/register         # Create user (any role)
DEL  /api/users/delete?username= # Delete user (SQL Injection)
GET  /api/products/all           # All products
GET  /api/products/search?category= # SQL Injection
GET  /api/products/find?name=    # SQL Injection + XSS
POST /api/products/add           # Add product
```

### Admin Endpoints (No Authentication)
```
GET  /admin/config    # ALL secrets/API keys
GET  /admin/env       # All environment variables
POST /admin/ping      # Command Injection
POST /admin/template  # Text4Shell (CVE-2022-42889)
GET  /admin/file      # Path Traversal
```

### Web UI (XSS Vulnerable)
```
GET  /search?q=       # Reflected XSS (th:utext)
GET  /comment?text=   # Reflected + DOM XSS
GET  /debug?info=     # XSS + Info Disclosure
```

### Spring Actuator (All Exposed)
```
GET  /actuator/env        # Environment variables
GET  /actuator/heapdump   # JVM heap dump
GET  /actuator/beans      # All Spring beans
GET  /actuator/mappings   # All URL mappings
POST /actuator/shutdown   # Remote shutdown
GET  /actuator/loggers    # Log configuration
GET  /actuator/threaddump # Thread dump
```

### H2 Database Console
```
GET /h2-console   # Full database access (accessible from any host)
```

---

## 🔧 SAST Tool Configuration

**Recommended SAST tools to run:**
- **SonarQube** / SonarCloud
- **Checkmarx** (SAST)
- **Fortify Static Code Analyzer**
- **Semgrep** with Java rules
- **SpotBugs** + FindSecBugs plugin

**Expected SAST findings:**
- SQL Injection (Critical) - ~6 instances
- XSS / Reflected XSS (High) - ~8 instances
- Hardcoded Credentials (Critical) - ~10+ instances
- Insecure Logging (Medium) - ~6 instances
- Command Injection (Critical) - 1 instance
- Path Traversal (High) - 1 instance
- Weak Cryptography / MD5 (Medium) - 1 instance
- Insecure Deserialization (High) - 1 instance
- Missing security headers (Medium)

**Recommended SCA tools to run:**
- **OWASP Dependency-Check**
- **Snyk**
- **Mend (WhiteSource)**
- **JFrog Xray**
- **GitHub Dependabot**

---

## 📁 Project Structure

```
vulnerable-app/
├── pom.xml                          # Vulnerable dependencies
└── src/main/
    ├── java/com/example/vulnerableapp/
    │   ├── VulnerableApplication.java   # Main entry (Log4j)
    │   ├── controller/
    │   │   ├── AdminController.java     # Secrets, CmdInjection, PathTraversal
    │   │   ├── ProductController.java   # SQLi, XSS
    │   │   ├── UserController.java      # SQLi, Sensitive Data
    │   │   └── WebController.java       # XSS, InfoDisc
    │   ├── service/
    │   │   ├── UserService.java         # SQLi (5 instances), Plain-text PWD
    │   │   └── ProductService.java      # SQLi (2 instances)
    │   ├── model/
    │   │   ├── User.java                # Unencrypted SSN/CC fields
    │   │   └── Product.java
    │   ├── config/
    │   │   ├── SecurityConfig.java      # CORS wildcard, No Auth
    │   │   └── DataInitializer.java     # Plain-text seed data
    │   └── util/
    │       └── VulnerableUtils.java     # Hardcoded secrets, Text4Shell, CmdInjection
    └── resources/
        ├── application.properties       # Misconfigs, exposed actuator, hardcoded secrets
        └── templates/
            ├── index.html               # Info disclosure
            ├── search.html              # Reflected XSS (th:utext + DOM)
            ├── comment.html             # Reflected + DOM XSS
            └── debug.html               # XSS + Environment Disclosure
```
