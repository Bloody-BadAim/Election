# Frontend Stage
FROM node:20 AS frontend-build
WORKDIR /frontend-vue

# Copy only package.json and package-lock.json first for dependency installation
COPY frontend-vue/package*.json ./

# Install dependencies
RUN npm install

# Copy the rest of the frontend code
COPY frontend-vue/ .

# Build the frontend
RUN npm run build

# Backend Stage
FROM eclipse-temurin:17-jdk AS backend-build
WORKDIR /backend-java

# Copy Maven wrapper and source code
COPY backend-java/ .

# Package the backend
RUN ./mvnw clean package -DskipTests

# Final Stage
FROM nginx:stable-alpine AS final
WORKDIR /app

# Copy backend JAR
COPY --from=backend-build /backend-java/target/*.jar /app/backend.jar

# Copy frontend built files
COPY --from=frontend-build /frontend-vue/dist /usr/share/nginx/html

# Add a custom Nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Expose ports
EXPOSE 8080

# Start backend and Nginx
CMD ["sh", "-c", "java -jar /app/backend.jar & nginx -g 'daemon off;'"]
