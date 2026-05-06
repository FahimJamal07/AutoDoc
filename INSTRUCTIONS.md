# Auto-Doc: Automatic README Generator - Project Setup Guide

## 📋 Project Overview
Auto-Doc is a Full Stack application that automatically generates professional README.md files from your project source code and metadata using AI.

**Tech Stack:**
- **Backend**: SpringBoot (Java 17+)
- **Frontend**: React + TypeScript with modern UI design
- **Database**: PostgreSQL
- **AI Integration**: Claude API or LLM of choice
- **Build**: Maven (Backend), Vite (Frontend)

---

## 🏗️ Project Structure

```
auto-doc/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/autodoc/
│   │   │   │   ├── controller/
│   │   │   │   ├── service/
│   │   │   │   ├── repository/
│   │   │   │   ├── model/
│   │   │   │   ├── config/
│   │   │   │   └── AutoDocApplication.java
│   │   │   └── resources/
│   │   │       └── application.yml
│   │   └── test/
│   ├── pom.xml
│   
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   ├── Editor/
│   │   │   ├── Preview/
│   │   │   ├── FileUpload/
│   │   │   └── Dashboard/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── types/
│   │   ├── styles/
│   │   └── App.tsx
│   ├── package.json
│   ├── vite.config.ts
│   └── Dockerfile
├── docker-compose.yml
├── .env.example
└── README.md
```

---

## 🚀 Quick Start Commands

### Backend Setup
```bash
# Create SpringBoot project
mvn archetype:generate \
  -DgroupId=com.autodoc \
  -DartifactId=auto-doc-backend \
  -DarchetypeArtifactId=maven-archetype-quickstart

# Install dependencies
cd backend && mvn clean install

# Run SpringBoot app
mvn spring-boot:run
```

### Frontend Setup
```bash
# Create Vite + React + TypeScript project
npm create vite@latest auto-doc-frontend -- --template react-ts

# Install dependencies
cd frontend && npm install

# Run dev server
npm run dev

# Build for production
npm run build
```

---

## 📦 Core Features to Implement

### Phase 1: MVP
- [ ] File upload (project files/repo structure)
- [ ] Basic README generation
- [ ] Preview mode
- [ ] Download README

### Phase 2: Enhancement
- [ ] Multiple README templates
- [ ] Customizable sections
- [ ] API integration with LLM
- [ ] Project metadata extraction

### Phase 3: Advanced
- [ ] Batch processing
- [ ] User authentication
- [ ] Project history
- [ ] Collaboration features

---

## 🎨 UI/UX Guidelines

### Design Principles
- **Modern & Clean**: Minimalist interface with clear hierarchy
- **Responsive**: Mobile-first approach
- **Accessible**: WCAG 2.1 AA compliant
- **Fast**: Optimized performance

### Color Palette (Suggested)
- Primary: `#2563eb` (Blue)
- Secondary: `#10b981` (Green)
- Accent: `#f59e0b` (Amber)
- Dark: `#1f2937`, Light: `#f9fafb`

### Key Pages
1. **Dashboard** - Project overview & recent READMEs
2. **Generator** - Upload & configure README generation
3. **Editor** - Edit generated README with live preview
4. **Settings** - User preferences & API keys

---

## 🔑 Key Dependencies

### Backend (pom.xml)
```
- spring-boot-starter-web
- spring-boot-starter-data-jpa
- spring-boot-starter-security
- postgresql
- lombok
- jackson
- maven-compiler-plugin (Java 17)
```

### Frontend (package.json)
```
- react@18
- typescript
- vite
- tailwindcss
- shadcn/ui (or similar component library)
- axios
- zustand (state management)
- react-router-dom
```

---

## 📝 Development Workflow

### Backend Development
1. Start with entity models (Project, README, User)
2. Create repository layer with Spring Data JPA
3. Implement service layer with business logic
4. Build REST controllers with proper error handling
5. Add comprehensive tests

### Frontend Development
1. Create component structure and layouts
2. Implement page routing
3. Build reusable UI components
4. Integrate API calls
5. Add state management
6. Implement responsive design

---

## 🔗 API Endpoints (Backend)

```
POST   /api/projects                  - Create project
GET    /api/projects                  - List projects
GET    /api/projects/{id}             - Get project details
POST   /api/readme/generate           - Generate README
PUT    /api/readme/{id}               - Update README
GET    /api/readme/{id}               - Get README
DELETE /api/projects/{id}             - Delete project
GET    /api/readme/{id}/download      - Download README
```

---

## 🧪 Testing Strategy

### Backend
- Unit tests for services (JUnit 5)
- Integration tests for controllers
- Mock LLM API responses
- Test coverage target: 80%+

### Frontend
- Component tests (React Testing Library)
- E2E tests (Playwright/Cypress)
- Visual regression tests
- Test coverage target: 70%+

---

## 🐳 Docker Setup

### docker-compose.yml structure
- PostgreSQL service
- Backend service (SpringBoot)
- Frontend service (Nginx)
- Network configuration

---

## 📊 Development Phases & Prompts

See the separate `PROMPTS.md` file for detailed, copy-paste ready prompts for:
- Backend Architecture & Setup
- API Development
- Frontend Component Building
- UI/UX Implementation
- Database Design
- Integration & Deployment

---

## ⚙️ Environment Configuration

Create `.env` file:
```
# Backend
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/autodoc
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=password
SPRING_JPA_HIBERNATE_DDL_AUTO=update
LLM_API_KEY=your_api_key_here
LLM_MODEL=claude-3-sonnet

# Frontend
VITE_API_URL=http://localhost:8080/api
VITE_APP_NAME=Auto-Doc
```

---

## 📈 Success Metrics

- Page load time: < 2 seconds
- API response time: < 500ms
- README generation time: < 10 seconds
- User satisfaction: 4.5+ / 5
- Mobile accessibility score: 90+

---

## 🤝 Contributing

Follow conventional commits:
- `feat:` New feature
- `fix:` Bug fix
- `docs:` Documentation
- `style:` Code style
- `refactor:` Code refactoring
- `test:` Test additions

---

## 📚 Useful Resources

- SpringBoot Docs: https://spring.io/projects/spring-boot
- React Docs: https://react.dev
- Tailwind CSS: https://tailwindcss.com
- PostgreSQL: https://www.postgresql.org/docs/
- REST API Best Practices: https://restfulapi.net/

---

*Last Updated: 2026*
