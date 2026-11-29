# KingMC BaseHunter — Fabric 1.21.11

## Phím điều khiển
- `B`: quét dữ liệu đã được client tải.
- `N`: bật/tắt scanner.

## Tìm kiếm
- Chest, Barrel, Shulker (block entity mà client đang biết).
- Budding Amethyst, Amethyst Cluster, Amethyst Block trong bán kính 24 block quanh người chơi.

## Build
Yêu cầu JDK 21, Gradle và kết nối tải dependency lần đầu.

```bash
gradle build
```

JAR sẽ nằm trong `build/libs/`. Chép JAR vào `mods` của profile Fabric 1.21.11.

## Giới hạn
Đây là mã nguồn project, chưa được biên dịch/kiểm thử trong môi trường này. Mod chỉ phân tích dữ liệu mà client đã nhận và chunk đang tải; không đọc chunk chưa tải, không khai thác packet và không bypass anti-cheat. Amethyst block riêng lẻ không chứng minh có base.
