# Phần 1 - Phân tích logic kịch bản phức tạp

## Kịch bản
- Ban đầu: Product X có `stock = 10`, `price = 100`.
- User A thêm vào giỏ `5` sản phẩm X.
- User B mua thành công `3` sản phẩm X, tồn kho thực tế còn `7`.
- User A quay lại và cập nhật số lượng trong giỏ từ `5 -> 7`.

## Các điểm dễ lỗi trong ShoppingCartService
1. **Race condition về tồn kho**  
   Nếu service chỉ kiểm tra theo dữ liệu cũ hoặc kiểm tra không đúng thời điểm cập nhật, hệ thống có thể chấp nhận số lượng không còn hợp lệ với tồn kho mới.

2. **Kiểm tra sai điều kiện khi update số lượng**  
   Một số implementation kiểm tra phần tăng thêm (`delta = 2`) thay vì kiểm tra số lượng cuối (`newQuantity = 7`) với tồn kho hiện tại. Cách này dễ gây sai logic khi tồn kho thay đổi liên tục.

3. **Dùng giá cũ trong giỏ thay vì giá hiện hành**  
   Nếu giỏ lưu cứng đơn giá lúc thêm hàng và không tính lại theo `Product.price` hiện tại, tổng tiền sẽ sai và vi phạm quy tắc nghiệp vụ.

4. **Xử lý sản phẩm đã bị xóa không tường minh**  
   Khi product đã bị xóa khỏi hệ thống nhưng vẫn còn trong giỏ:
   - `update` có thể ném lỗi mơ hồ/500 nếu không kiểm soát.
   - `remove` có thể thất bại không cần thiết nếu service bắt buộc phải đọc product trước.

5. **Dữ liệu giỏ không nhất quán**  
   Nếu không có kiểm tra quantity dương (`> 0`), có thể phát sinh `0` hoặc âm trong cart item, làm sai tổng tiền và flow checkout.

## Ngoại lệ/hành vi không mong muốn có thể xảy ra
- Chấp nhận update số lượng vượt quá tồn kho mới.
- Tính tổng tiền theo giá cũ, gây thất thoát doanh thu.
- Lỗi 500 khi product đã bị xóa nhưng user thao tác giỏ.
- Không tạo giỏ tự động khi user chưa có giỏ.
- Trạng thái giỏ sau `save()` không phản ánh đúng item/total do thiếu kiểm tra hoặc thiếu test verify.

## Kết luận
Để tránh các lỗi trên, service cần:
- Validate quantity `> 0`.
- Luôn kiểm tra tồn kho theo **số lượng cuối cùng yêu cầu**.
- Tính total theo **giá hiện hành** của product.
- `remove` phải xử lý được cả trường hợp product đã bị xóa khỏi hệ thống.
- Có unit test bao phủ đầy đủ happy/unhappy path và case tồn kho thay đổi do người dùng khác.
