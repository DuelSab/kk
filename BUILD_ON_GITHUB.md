# Build trên GitHub Actions

Mình đã thêm workflow `.github/workflows/build.yml`. Môi trường tạo file hiện tại không có Gradle và không truy cập được máy chủ tải Gradle/dependencies, nên không thể chạy build tại đây.

Để GitHub build:
1. Tạo repository GitHub mới.
2. Upload toàn bộ nội dung thư mục project này lên repository (không chỉ ZIP lồng bên trong).
3. Mở tab Actions và chạy workflow `Build Fabric mod` (Run workflow), hoặc push lên nhánh `main`/`master`.
4. Nếu build thành công, mở lần chạy workflow và tải artifact `kingmc-basehunter-fabric-1.21.11`.

Artifact chỉ xác nhận build thành công, không chứng minh tương thích trên KingMC/PojavLauncher hoặc không bị anti-cheat xử lý. Hãy thử trong world riêng trước.
