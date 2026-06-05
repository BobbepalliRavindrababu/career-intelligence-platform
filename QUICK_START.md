# Career Intelligence Platform - Quick Start Guide

## 🚀 Running the Project

### Backend (Spring Boot 3.3.0)

```bash
# Navigate to project root
cd /workspaces/career-intelligence-platform

# Compile and package
mvn clean compile

# Run the Spring Boot application
mvn spring-boot:run

# Backend will start on: http://localhost:8080
# API Endpoint: POST /api/career/analyze
```

### Frontend (React + Vite)

```bash
# Navigate to frontend folder
cd /workspaces/career-intelligence-platform/frontend

# Install dependencies (if not already done)
npm install

# Start Vite dev server
npm run dev

# Frontend will start on: http://localhost:5173
```

---

## 📋 Configuration Checklist

Before running the application, ensure:

- [ ] Database password set in environment variable or `application.properties`
- [ ] Gemini API key configured: `app.ai.gemini.key`
- [ ] Tavily API key configured: `app.ai.tavily.key`
- [ ] Node.js v18+ installed
- [ ] Java 17 installed

---

## 🔐 Security Best Practices

1. **Never commit credentials** to version control
2. Use environment variables for sensitive data:
   ```bash
   export DB_PASSWORD=your_actual_password
   export GEMINI_API_KEY=your_key
   export TAVILY_API_KEY=your_key
   ```

3. Set in `application.properties`:
   ```properties
   spring.datasource.password=${DB_PASSWORD}
   app.ai.gemini.key=${GEMINI_API_KEY}
   app.ai.tavily.key=${TAVILY_API_KEY}
   ```

---

## 📁 Project Structure

```
career-intelligence-platform/
├── src/                          # Backend (Spring Boot)
│   └── main/
│       ├── java/
│       │   └── com/careerintel/platform/
│       │       ├── PlatformApplication.java
│       │       ├── config/
│       │       ├── controller/
│       │       ├── model/
│       │       └── service/
│       └── resources/
│           └── application.properties
├── frontend/                     # Frontend (React + Vite)
│   ├── src/
│   ├── package.json
│   ├── vite.config.js
│   ├── tailwind.config.js
│   └── postcss.config.js
├── pom.xml                       # Maven build
└── README.md
```

---

## 🔧 Useful Commands

```bash
# Backend
mvn clean compile              # Compile only
mvn clean package              # Build JAR
mvn spring-boot:run            # Run app
mvn test                        # Run tests

# Frontend
npm run dev                     # Start dev server
npm run build                   # Build for production
npm run lint                    # Check code quality
npm run preview                 # Preview production build
```

---

## ⚠️ Known Issues & Solutions

### Issue: `npm: command not found`
**Solution**: Install Node.js v18+ or use `nvm`

### Issue: Database connection fails
**Solution**: Check credentials in `application.properties` and ensure Neon DB is accessible

### Issue: API keys return 401 errors
**Solution**: Ensure Gemini and Tavily API keys are valid and properly set

---

## 📞 Support

For detailed API documentation, check `CareerController.java` for endpoint details.
