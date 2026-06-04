# Stage 1: Build stage (Sử dụng Image có sẵn Gradle để tránh download .zip)
FROM gradle:8-jdk17-alpine AS build
WORKDIR /app

# Copy các tệp cấu hình trước để tận dụng cache của Docker layers
COPY build.gradle settings.gradle ./
COPY src ./src

# Sử dụng Docker BuildKit Cache Mount để lưu trữ thư viện Gradle (Không tải lại)
# Lần đầu tiên sẽ tải, các lần sau sẽ lấy từ bộ nhớ cache của Docker trên máy bạn.
RUN --mount=type=cache,target=/home/gradle/.gradle \
    gradle bootJar -x test --no-daemon

# Stage 2: Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy file JAR đã build từ stage 1
COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
