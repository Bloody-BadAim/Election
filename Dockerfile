# Frontend Stage
FROM node:20 AS frontend-build
WORKDIR /frontend-vue

# Install dependencies and build the frontend
COPY frontend-vue/package*.json ./
RUN npm install
COPY frontend-vue/ .
RUN npm run build

# Backend Stage
FROM eclipse-temurin:17-jdk AS backend-build
WORKDIR /backend-java

# Build the backend JAR
COPY backend-java/ .
RUN ./mvnw clean package -DskipTests

# Final Stage
FROM nginx:stable-alpine AS final
WORKDIR /app

# Install Java in the final image
RUN apk add --no-cache openjdk17

# Copy backend JAR
COPY --from=backend-build /backend-java/target/*.jar /app/backend.jar

# Copy frontend build files
COPY --from=frontend-build /frontend-vue/dist /usr/share/nginx/html

# Copy Nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Expose the port
EXPOSE 8080

# Start both backend and Nginx
CMD ["sh", "-c", "java -jar /app/backend.jar & nginx -g 'daemon off;'"]
