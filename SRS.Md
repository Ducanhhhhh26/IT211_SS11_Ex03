Bối cảnh & Nghiệp vụ

Bạn là lập trình viên cấp cao của một hệ thống thương mại điện tử lớn. Module giỏ hàng của bạn vừa được cập nhật với các quy tắc nghiệp vụ phức tạp hơn liên quan đến tồn kho, giới hạn sản phẩm, và tính toán tổng tiền. Khách hàng gặp phải tình trạng giỏ hàng không thể cập nhật, hoặc thêm sản phẩm bị từ chối với thông báo lỗi không rõ ràng. Điều này không chỉ gây khó chịu cho người dùng mà còn ảnh hưởng trực tiếp đến doanh thu của hệ thống. Nhiệm vụ của bạn là phải đảm bảo lớp ShoppingCartService xử lý đúng tất cả các kịch bản, bao gồm cả các trường hợp biên và các tình huống lỗi phát sinh từ các tương tác phức tạp.

Quy tắc nghiệp vụ

Để đảm bảo tính toàn vẹn và chính xác của giỏ hàng, các quy tắc nghiệp vụ sau cần được tuân thủ nghiêm ngặt:

Kiểm tra tồn kho: Người dùng chỉ có thể thêm hoặc cập nhật số lượng sản phẩm trong giỏ hàng nếu tồn kho hiện tại của sản phẩm đó đủ để đáp ứng yêu cầu.
Số lượng dương: Số lượng của bất kỳ sản phẩm nào trong giỏ hàng phải luôn là một số nguyên dương (> 0).
Giá hiện hành: Giá của sản phẩm trong giỏ phải luôn được tính dựa trên giá hiện hành của sản phẩm, không phải giá tại thời điểm thêm vào giỏ. Điều này đảm bảo người dùng luôn thanh toán đúng với giá niêm yết mới nhất.
Xử lý sản phẩm bị xóa: Nếu một sản phẩm đã bị xóa khỏi hệ thống (ví dụ: không còn kinh doanh) nhưng vẫn còn tồn tại trong giỏ hàng của người dùng, việc cập nhật hoặc xóa sản phẩm đó khỏi giỏ phải được xử lý một cách tường minh và hợp lý, tránh gây ra lỗi hoặc nhầm lẫn cho người dùng.
Vấn đề hiện tại

Các lỗi phát sinh khi tương tác với giỏ hàng thường liên quan đến dữ liệu không nhất quán giữa dữ liệu sản phẩm (Product) và giỏ hàng (ShoppingCart), hoặc các phép tính số lượng không chặt chẽ, đặc biệt trong các tình huống đa người dùng cùng truy cập và thay đổi dữ liệu đồng thời. Điều này dẫn đến trải nghiệm người dùng kém, giỏ hàng không được cập nhật chính xác, và có thể gây mất doanh thu do khách hàng không thể hoàn tất đơn hàng.

Yêu cầu nộp bài

Phần 1 - Phân tích logic: Mô tả chi tiết một kịch bản làm việc phức tạp trong môi trường thương mại điện tử. Ví dụ: người dùng A thêm một sản phẩm X vào giỏ hàng với số lượng 5. Ngay sau đó, một người dùng B khác mua hết 3 sản phẩm X, làm giảm tồn kho của sản phẩm X. Tiếp theo, người dùng A cố gắng cập nhật số lượng sản phẩm X trong giỏ của mình lên 7. Phân tích những điểm tiềm ẩn có thể gây lỗi trong ShoppingCartService với các quy tắc nghiệp vụ đã cho trong kịch bản này. Nêu rõ những ngoại lệ hoặc hành vi không mong muốn có thể xảy ra nếu ShoppingCartService không được thiết kế và kiểm thử kỹ lưỡng.

Phần 2 - Thực thi: Dựa trên ShoppingCartService và các dependency ProductRepository, CartRepository đã được cung cấp trong tài liệu Lesson 03, viết một lớp kiểm thử ShoppingCartServiceTest sử dụng JUnit 5 và Mockito. Bạn cần viết ít nhất 8-10 test cases để kiểm thử kỹ lưỡng ba phương thức chính: addProductToCart, updateProductQuantity, và removeProductFromCart. Các test cases cần bao gồm:

Tất cả các Happy Path (kịch bản thành công) đã được nêu trong Lesson 03.
Tất cả các Unhappy Path (kịch bản lỗi) đã được nêu trong Lesson 03.
Một trường hợp kiểm thử việc cập nhật số lượng của một sản phẩm trong giỏ vượt quá tồn kho mới sau khi tồn kho của sản phẩm đã giảm do người dùng khác mua (tương tự như kịch bản bạn phân tích ở Phần 1).
Kiểm tra việc thêm sản phẩm vào một giỏ hàng chưa tồn tại (đòi hỏi ShoppingCartService phải tự động tạo giỏ mới cho người dùng).
Kiểm tra hành vi khi cố gắng xóa một sản phẩm khỏi giỏ hàng mà sản phẩm đó đã bị xóa hoàn toàn khỏi hệ thống (tức là productRepository.findById trả về Optional.empty() hoặc null).
Đảm bảo sử dụng when().thenReturn() cho từng kịch bản để mô phỏng hành vi của các dependency (ProductRepository, CartRepository) và verify() chi tiết để kiểm tra tương tác với các mock object, đảm bảo các phương thức thích hợp được gọi với đúng tham số.

(Gợi ý: Sử dụng ArgumentCaptor để kiểm tra giá trị của đối tượng ShoppingCart được save() vào CartRepository có chính xác hay không sau khi thêm/xóa/cập nhật CartItem. Điều này đặc biệt hữu ích để xác minh chính xác các thay đổi trong danh sách CartItem và các thuộc tính khác của giỏ hàng.)