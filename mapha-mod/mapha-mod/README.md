# Mapha – Ma Pháp (Fabric 1.21.1)

6 hệ phép: Lửa, Băng, Nước, Cây, Đất, Lôi – mỗi hệ 5–6 skill, khắc hệ, độ hiếm, level theo kinh nghiệm,
quái (Goblin, Slime, Sói Lôi, Orc), boss Sói Vương, thuốc hồi mana.

## Build
1. Cài JDK 21 và Gradle 8.10+ (hoặc mở bằng IntelliJ).
2. Trong thư mục này: `gradle wrapper` rồi `./gradlew build`
3. File mod: `build/libs/mapha-*.jar` (cần Fabric Loader + Fabric API 1.21.1).
Lưu ý: mã chưa được biên dịch thử. Nếu có lỗi build, hãy gửi log để sửa.

## Điều khiển
Z X C V B N = skill 1..6 | G = đổi hệ | K = bảng phép | Shift khi cast = Overcharge (x2 mana, x1.6 sức mạnh)
Lôi skill 3: bấm chuột trái để bắn từng cầu sét.

## Lệnh (OP)
/mapha set <hệ> | all | reroll | mana | boss

## Cách mình hiểu thiết kế
- Level phép = 1 + cấp kinh nghiệm / 5
- "Bứu địa ngục" = Nether Wart; quặng: sắt, vàng, kim cương, ngọc lục bảo, mảnh netherite
- Hệ khắc: x1.5 / x0.5 sát thương
