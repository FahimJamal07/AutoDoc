# Auto-Doc: Quick Start Guide 🚀

Get **Auto-Doc** up and running in 30 minutes!

---

## 📋 Prerequisites

- **Java 17+** - Download from [oracle.com](https://www.oracle.com/java/technologies/downloads/)
- **Node.js 18+** - Download from [nodejs.org](https://nodejs.org)
- **PostgreSQL 14+** - Download from [postgresql.org](https://www.postgresql.org/download/)
- **Maven 3.8+** - Comes with most Java installations
- **Git** - For version control

### Verify Installation
```bash
java -version
node --version
npm --version
mvn --version
psql --version
```

---

## 🏗️ Project Initialization (5 minutes)

### 1. Create Project Directory
```bash
mkdir auto-doc && cd auto-doc
git init
```

### 2. Create Backend (SpringBoot)
```bash
# Using Spring Boot CLI (recommended)
spring boot new --from https://start.spring.io \
  --build maven \
  --javaVersion 17 \
  --dependencies web,data-jpa,postgresql \
  backend

# OR manually create with Maven
mvn archetype:generate \
  -DgroupId=com.autodoc \
  -DartifactId=backend \
  -DarchetypeArtifactId=maven-archetype-quickstart \
  -DinteractiveMode=false
```

### 3. Create Frontend (React + Vite)
```bash
npm create vite@latest frontend -- --template react-ts
cd frontend
npm install

# Install essential dependencies
npm install axios zustand react-router-dom
npm install -D tailwindcss postcss autoprefixer
npx tailwindcss init -p
```

### 4. Setup Database
```bash
# Create PostgreSQL database
psql -U postgres -c "CREATE DATABASE autodoc;"
psql -U postgres -c "CREATE USER autodoc_user WITH PASSWORD 'autoDocPass123';"
psql -U postgres -c "ALTER ROLE autodoc_user CREATEDB;"
psql -U postgres -d autodoc -c "GRANT ALL PRIVILEGES ON DATABASE autodoc TO autodoc_user;"
```

---

## ⚙️ Configuration (5 minutes)

### Backend Configuration

**Create `backend/src/main/resources/application.yml`:**

```yaml
spring:
  application:
    name: auto-doc-backend
  
  datasource:
    url: jdbc:postgresql://localhost:5432/autodoc
    username: autodoc_user
    password: autoDocPass123
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        jdbc:
          batch_size: 20
        order_inserts: true
        order_updates: true

server:
  port: 8080
  servlet:
    context-path: /api

logging:
  level:
    root: INFO
    com.autodoc: DEBUG
```

**Add to `backend/pom.xml` (dependencies section):**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.6.0</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>1.18.30</version>
    <optional>true</optional>
</dependency>
```

### Frontend Configuration

**Create `frontend/.env`:**

```
VITE_API_URL=http://localhost:8080/api
VITE_APP_NAME=Auto-Doc
```

**Update `frontend/vite.config.ts`:**

```typescript
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      }
    }
  }
})
```

---

## 🎨 Setup TailwindCSS (3 minutes)

**Update `frontend/tailwind.config.js`:**

```js
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: '#2563eb',
        secondary: '#10b981',
        accent: '#f59e0b',
      }
    },
  },
  plugins: [],
}
```

**Update `frontend/src/index.css`:**

```css
@tailwind base;
@tailwind components;
@tailwind utilities;

@layer components {
  .btn-primary {
    @apply px-6 py-3 bg-primary-500 text-white rounded-md font-semibold hover:bg-primary-600 transition-colors;
  }
  
  .btn-secondary {
    @apply px-6 py-3 bg-gray-200 text-gray-900 rounded-md font-semibold hover:bg-gray-300 transition-colors;
  }
}
```

---

## 🚀 Run the Project (2 minutes)

### Terminal 1: Start Backend
```bash
cd backend
mvn clean install
mvn spring-boot:run

# Expected output:
# Started AutoDocApplication in X seconds
# Server is running on http://localhost:8080
```

### Terminal 2: Start Frontend
```bash
cd frontend
npm run dev

# Expected output:
# ➜  Local:   http://localhost:5173/
```

### Terminal 3: Verify Database
```bash
psql -U autodoc_user -d autodoc -c "\dt"
```

**🎉 You're ready to develop!**

---

## 📁 Project Structure Quick Reference

```
auto-doc/
├── backend/                          # SpringBoot Backend
│   ├── src/main/java/com/autodoc/
│   │   ├── controller/               # REST Controllers
│   │   ├── service/                  # Business Logic
│   │   ├── repository/               # Data Access
│   │   ├── model/                    # JPA Entities
│   │   ├── dto/                      # Data Transfer Objects
│   │   ├── config/                   # Spring Configuration
│   │   └── AutoDocApplication.java   # Main Entry Point
│   ├── src/main/resources/
│   │   └── application.yml           # Configuration
│   └── pom.xml                       # Maven Dependencies
│
├── frontend/                         # React Frontend
│   ├── src/
│   │   ├── components/               # Reusable Components
│   │   ├── pages/                    # Page Components
│   │   ├── services/                 # API & Utils
│   │   ├── hooks/                    # Custom React Hooks
│   │   ├── types/                    # TypeScript Interfaces
│   │   ├── stores/                   # Zustand State
│   │   ├── styles/                   # Global Styles
│   │   ├── App.tsx                   # Root Component
│   │   └── main.tsx                  # Entry Point
│   ├── public/                       # Static Assets
│   ├── package.json                  # Dependencies
│   ├── vite.config.ts                # Vite Config
│   ├── tailwind.config.js            # Tailwind Config
│   └── tsconfig.json                 # TypeScript Config
│
└── README.md                         # Project Readme
```

---

## 🔥 Next Steps: Building Features

### Step 1: Create Backend Models
Use **Prompt 2.2** from `PROMPTS.md` to create JPA entities.

### Step 2: Build API Endpoints
Use **Prompt 3.1** to create Project Management API.

### Step 3: Design Frontend Components
Use **Prompt 4.1** to build Dashboard component.

### Step 4: Connect Frontend to Backend
Use **Prompt 5.1** to create API client layer.

**👉 Follow the prompts in `PROMPTS.md` for detailed implementation guidance!**

---

## 🐛 Common Issues & Solutions

### Issue: Cannot connect to PostgreSQL
```bash
# Check if PostgreSQL is running
pg_isready

# If not, start it
# Windows: Services app → PostgreSQL → Start
# Mac: brew services start postgresql
# Linux: sudo service postgresql start
```

### Issue: Spring Boot won't start on port 8080
```
Error: Address already in use

Solution:
# Kill the process using port 8080
# Windows: netstat -ano | findstr :8080 → taskkill /PID <PID>
# Mac/Linux: lsof -i :8080 → kill -9 <PID>

# Or change the port in application.yml
server.port: 8081
```

### Issue: React/Node modules missing
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

### Issue: CORS errors when calling API
```
Add to backend: application.yml
server:
  servlet:
    context-path: /api

And configure CORS in Spring:
@Configuration
public class CorsConfig {
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                    .allowedOrigins("http://localhost:5173")
                    .allowedMethods("*");
            }
        };
    }
}
```

---

## 📚 Learn More

### Backend Resources
- Spring Boot Docs: https://spring.io/projects/spring-boot/
- JPA Documentation: https://spring.io/projects/spring-data-jpa
- PostgreSQL Docs: https://www.postgresql.org/docs/

### Frontend Resources
- React Documentation: https://react.dev
- TailwindCSS: https://tailwindcss.com/docs
- Vite Guide: https://vitejs.dev/guide/

### Architecture Resources
- REST API Best Practices: https://restfulapi.net/
- Clean Code: https://github.com/ryanmcdermott/clean-code-javascript

---

## 📊 Development Checklist

- [ ] Backend running on http://localhost:8080
- [ ] Frontend running on http://localhost:5173
- [ ] Database connected and tables created
- [ ] Can make API calls from browser console
- [ ] Components render without errors
- [ ] TailwindCSS styling working
- [ ] Git repository initialized with .gitignore

---

## 🎓 Learning Path

1. **Week 1**: Setup, database schema, basic models
2. **Week 2**: API endpoints, service layer
3. **Week 3**: Frontend components, routing
4. **Week 4**: API integration, state management
5. **Week 5**: Advanced features, real-time updates
6. **Week 6**: Testing, optimization, deployment

---

## 💡 Pro Tips

1. **Use Rest Client in VS Code** for testing APIs without Postman
2. **Enable format on save** in your editor
3. **Use Git early and commit often**
4. **Test as you build** - don't wait until the end
5. **Reference DESIGN_SYSTEM.md** while building UI components

---

## 🆘 Getting Help

If you get stuck:

1. Check the relevant prompt in `PROMPTS.md`
2. Read error messages carefully
3. Check logs in browser console and server terminal
4. Google the error message
5. Ask Claude to debug the issue!

---

**Ready to build? Start with Prompt 1.1 from `PROMPTS.md`! 🚀**

---

*Last updated: 2026 | Auto-Doc Project*
