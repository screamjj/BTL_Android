# Kịch bản Test thủ công - MongoDB Repository (`mongo_repo.py`)

## 1. Điều kiện tiên quyết
- Đã cấu hình biến `MONGO_URI` và `MONGO_DB_NAME=spendmate_db` trong file `spendmate_backend/.env`.
- Đã cài đặt thư viện trong thư mục `spendmate_backend` bằng lệnh: `pip install -r requirements.txt`

## 2. Danh sách Test Cases

| Mã TC | Tên Test Case | Các bước thực hiện | Kết quả mong đợi (Expected Result) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| **TC01** | Kiểm tra kết nối Atlas qua `MONGO_URI` | 1. Mở Terminal tại thư mục `spendmate_backend`.<br>2. Chạy lệnh: `python -c "from mongo_repo import get_repo; print(get_repo().ping())"` | Terminal in ra `True`, không phát sinh lỗi `ServerSelectionTimeoutError` hay `ValueError`. | Pass |
| **TC02** | Chạy `get_all()` từ Python Shell | 1. Mở Python Shell: `python`<br>2. Chạy: `from mongo_repo import get_all; data = get_all()`<br>3. In số lượng bản ghi: `print({k: len(v) for k, v in data.items()})` | Trả về dictionary đủ 6 keys với dữ liệu thật từ Atlas: `{'users': 1, 'categories': 10, 'transactions': 19, 'budgets': 6, 'savings_goals': 3, 'ai_rules': 3}`. | Pass |
| **TC03** | Kiểm tra định dạng & sắp xếp dữ liệu | Trong Python Shell, kiểm tra bản ghi đầu tiên của `transactions`: `print(data["transactions"][0])` | Không chứa trường `_id` (ObjectId), có đủ các trường khớp `TransactionEntity` (`id`, `title`, `amount`, `type`, `categoryId`, `date`, `note`, `isAiDraft`) và sắp xếp theo `date` giảm dần. | Pass |
| **TC04** | Xử lý lỗi khi thiếu `MONGO_URI` | Tạm đổi tên biến `MONGO_URI` trong `.env` và chạy `python mongo_repo.py` | Báo lỗi rõ ràng `ValueError: Thiếu biến môi trường MONGO_URI trong file .env` thay vì treo kết nối. | Pass |
