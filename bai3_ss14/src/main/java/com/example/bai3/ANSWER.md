## I/O Analysis
- Input: productId (Long), quantity (Integer)
- Output: String message (thông báo kết quả đặt hàng)

## Giải pháp đề xuất
Sử dụng Optimistic Lock với annotation @Version để ngăn chặn bán lố, 
kết hợp với retry mechanism khi xảy ra conflict.

## Các bước thực hiện
1. Mở Session và bắt đầu Transaction
2. Kiểm tra tồn kho sản phẩm
3. Kiểm tra đủ hàng không, nếu không đủ thì rollback
4. Giảm số lượng tồn kho
5. Tạo đơn hàng mới
6. Lưu product và order vào database
7. Commit transaction
8. Bắt OptimisticLockException để xử lý conflict
9. Rollback khi có lỗi và đóng session
