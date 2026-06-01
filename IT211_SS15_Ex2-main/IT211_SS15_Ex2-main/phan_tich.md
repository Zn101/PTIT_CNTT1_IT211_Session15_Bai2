# Phân tích logic: Bảo mật REST API và CSRF

## 1. Sự khác biệt giữa CSRF trong web truyền thống và REST API

Trong ứng dụng web truyền thống, người dùng thường đăng nhập bằng form login. Sau khi đăng nhập thành công, server tạo session và trình duyệt tự động lưu session id trong cookie. Ở các request sau, trình duyệt sẽ tự động gửi cookie này lên server. Vì cookie được gửi tự động, kẻ tấn công có thể lợi dụng người dùng đã đăng nhập để gửi request giả mạo từ một website khác. Đây là lý do cơ chế CSRF token được sử dụng để kiểm tra request có thật sự được gửi từ form hợp lệ của ứng dụng hay không.

Trong REST API dành cho mobile client hoặc API client, hệ thống thường sử dụng cơ chế xác thực stateless/token-based. Server không lưu session đăng nhập của người dùng. Client sau khi đăng nhập sẽ nhận token, ví dụ JWT, rồi chủ động gửi token trong header của request, thường là Authorization: Bearer <token>. Vì token không được trình duyệt tự động gửi như cookie session, nguy cơ CSRF thấp hơn trong trường hợp API chỉ phục vụ non-browser client.

## 2. Vì sao cấu hình mặc định không phù hợp với REST API?

Spring Security mặc định phù hợp với ứng dụng web truyền thống. Nó thường bật form login, session và CSRF protection. Khi áp dụng mặc định cho REST API, client có thể gặp các vấn đề như bị redirect sang trang login HTML, hoặc bị trả về lỗi 403 Forbidden khi gửi POST, PUT, DELETE mà không có CSRF token.

Điều này không phù hợp với mobile app hoặc API client vì các client này thường không sử dụng form login và cũng không duy trì session như trình duyệt web truyền thống.

## 3. Vì sao không nên vô hiệu hóa CSRF một cách mù quáng?

Không nên tắt CSRF cho mọi loại ứng dụng. Nếu ứng dụng là web truyền thống, dùng cookie session để xác thực người dùng, việc tắt CSRF có thể tạo ra lỗ hổng nghiêm trọng. Khi đó, kẻ tấn công có thể dụ người dùng đã đăng nhập truy cập một trang độc hại, rồi trang đó gửi request thay đổi dữ liệu đến hệ thống bằng cookie session có sẵn trong trình duyệt.

Ví dụ, nếu người dùng đang đăng nhập vào hệ thống quản trị, một website độc hại có thể gửi request POST, PUT hoặc DELETE để thay đổi dữ liệu nếu hệ thống không có CSRF protection. Vì vậy, chỉ nên tắt CSRF khi chắc chắn API phục vụ client không dựa vào cookie session, ví dụ REST API stateless dùng token trong header.

## 4. Hướng xử lý trong bài

Trong bài này, ứng dụng được thiết kế theo hướng REST API stateless/token-based. Vì vậy, cấu hình phù hợp là:

- Cho phép truy cập công khai vào /api/auth/register và /api/auth/login.
- Yêu cầu xác thực với tất cả endpoint còn lại trong /api/**.
- Tắt form login mặc định để API không bị redirect sang trang login.
- Cấu hình session theo STATELESS để server không lưu trạng thái đăng nhập.
- Vô hiệu hóa CSRF vì API không dùng form login và không dựa vào cookie session truyền thống.

Cấu hình này giúp REST API hoạt động phù hợp với mobile client hoặc API client, đồng thời tránh lỗi 403 Forbidden không mong muốn do thiếu CSRF token.