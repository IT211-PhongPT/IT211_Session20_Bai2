# Báo Cáo Bảo Mật & Phân Quyền Phòng Tranh - Artwork Gallery

Báo cáo này giải trình kiến trúc, phân quyền và cơ chế bảo mật xác thực Stateless dùng JWT cho hệ thống Quản lý Phòng tranh (Artwork Gallery).

---

## 1. So sánh Access Token và Refresh Token

| Tiêu chí | Access Token | Refresh Token |
| :--- | :--- | :--- |
| **Mục đích** | Đính kèm trong các request để xác thực quyền truy cập trực tiếp các tài nguyên API (như lấy danh sách tác phẩm). | Dùng riêng tại endpoint `/api/gallery/auth/refresh` để xin cấp Access Token mới mà không bắt người dùng đăng nhập lại. |
| **Vòng đời** | Ngắn (ví dụ: 15 phút) để hạn chế rủi ro khai thác nếu bị lộ. | Dài (ví dụ: 7 ngày) để tối ưu trải nghiệm sử dụng trên client. |
| **Lưu trữ phía Client** | Lưu trữ trong bộ nhớ tạm thời của ứng dụng (biến bộ nhớ / memory). | Lưu trữ trong **HTTP-only Cookie** với thuộc tính `Secure` và `SameSite=Strict`. |

---

## 2. Rủi ro rò rỉ Token và Vai trò của cờ `is_revoked` trong DB

### Rủi ro rò rỉ
* **Lộ Access Token**: Kẻ gian truy cập được tài nguyên bảo mật trong khoảng thời gian hiệu lực còn lại của token. Tuy nhiên, do thời gian sống ngắn, rủi ro bị hạn chế.
* **Lộ Refresh Token**: Kẻ gian có thể liên tục xin cấp Access Token mới để truy cập hệ thống lâu dài mà không cần đi qua lớp xác thực thông thường.

### Cơ chế phòng thủ với cờ `is_revoked` trong bảng `TokenSession`
Kiến trúc xác thực Stateless (không trạng thái) nguyên bản có một điểm yếu chết người: Server không có cách nào thu hồi một token hợp lệ trước thời điểm hết hạn của nó. Để giải quyết, hệ thống thiết kế bảng `TokenSession` lưu trữ trạng thái token tại cơ sở dữ liệu:
* **Bộ lọc kiểm soát (`JwtAuthenticationFilter`)**: Mọi request đi qua filter không chỉ được xác minh chữ ký số của JWT, mà còn bắt buộc truy vấn trạng thái bản ghi trong DB:
  `is_revoked = false` và `is_expired = false`
* **Vô hiệu hóa tức thì khi Đăng xuất (`logout`)**: Khi tài khoản đăng xuất, hệ thống tìm toàn bộ token của tài khoản đó còn hiệu lực trong database. Sử dụng **Java Stream API**, hệ thống lặp qua danh sách để chuyển cờ `is_revoked` và `is_expired` thành `true`.
* **Hiệu quả**: Kể cả khi Access Token bị kẻ tấn công lấy cắp và vẫn còn thời gian sống trên chuỗi ký tự JWT, yêu cầu truy cập của chúng vẫn bị chặn đứng ngay lập tức do hệ thống phát hiện cờ `is_revoked = true` tại DB.

---

## 3. Logic xử lý Phân quyền bằng Stream API (`ROLE_ADMIN` và `ROLE_ARTIST`)
Trong `ArtworkService`, việc phân quyền xem tác phẩm nghệ thuật được thực thi trực tiếp bằng Java Stream API để đảm bảo tốc độ xử lý tối ưu và tuyệt đối không sử dụng mảng:
* **ROLE_ADMIN**: Xem toàn bộ tác phẩm (kể cả tác phẩm chưa xuất bản `is_published = false`).
* **ROLE_ARTIST**: Chỉ xem tác phẩm đã xuất bản công khai (`is_published = true`) **CỘNG VỚI** các tác phẩm chưa xuất bản do chính họ sở hữu (`owner_id` khớp với username đang đăng nhập).

Mã logic xử lý bằng Stream lọc dữ liệu:
```java
return allArtworks.stream()
        .filter(art -> {
            if (isAdmin) return true;
            if (isArtist) return art.isPublished() || art.getOwner().getUsername().equals(username);
            return art.isPublished();
        })
        .map(art -> new ArtworkDTO(...))
        .toList();
```
