# Script Build Docker Image tại Local và đẩy lên Docker Hub (Bản JAR)
# Yêu cầu: Đã cài Docker Desktop và đang chạy.

$IMAGE_NAME = "docker.io/kien05071995329/cms:latest"

Write-Host "🚀 Bắt đầu quá trình Build Standard Docker Image tại Local..." -ForegroundColor Cyan

# 1. Thực hiện Build Docker Image (Sử dụng Multi-stage Dockerfile cho JAR)
docker build -t $IMAGE_NAME .

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Build thành công image: $IMAGE_NAME" -ForegroundColor Green
    Write-Host "--------------------------------------------------------"
    Write-Host "👉 Bước tiếp theo: Hãy chạy lệnh sau để đẩy lên Docker Hub:" -ForegroundColor Yellow
    Write-Host "docker push $IMAGE_NAME" -ForegroundColor White
    Write-Host "--------------------------------------------------------"
    Write-Host "💡 Lưu ý: Nếu báo lỗi quyền truy cập, hãy chạy lệnh này trước để đăng nhập:"
    Write-Host "docker login"
} else {
    Write-Host "❌ Build thất bại. Hãy kiểm tra xem Docker Desktop đã bật chưa." -ForegroundColor Red
}
