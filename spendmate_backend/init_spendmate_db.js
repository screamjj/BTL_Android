use("spendmate_db");

db.users.drop();
db.categories.drop();
db.transactions.drop();
db.budgets.drop();
db.savings_goals.drop();
db.ai_rules.drop();

// Hàm tiện ích tính ngày động theo thời điểm chạy script (giống InMemoryDatabase.kt)
function daysAgo(n) {
  const d = new Date();
  d.setDate(d.getDate() - n);
  return d.toISOString().split("T")[0];
}
function firstOfMonth(monthsAgo) {
  const d = new Date();
  d.setMonth(d.getMonth() - monthsAgo);
  d.setDate(1);
  return d.toISOString().split("T")[0];
}
const thisMonth = new Date().toISOString().slice(0, 7);

// 2. Seed Collection: users
db.users.insertOne({
  id: 1,
  email: "demo@smartspend.vn",
  password: "password123",
  name: "Demo User",
  persona: "happy"
});

// 3. Seed Collection: categories (10 danh mục gốc)
db.categories.insertMany([
  { id: 1, userId: null, name: "Ăn uống", icon: "restaurant", type: "EXPENSE", color: "#FF5722" },
  { id: 2, userId: null, name: "Di chuyển", icon: "directions_car", type: "EXPENSE", color: "#2196F3" },
  { id: 3, userId: null, name: "Mua sắm", icon: "shopping_bag", type: "EXPENSE", color: "#9C27B0" },
  { id: 4, userId: null, name: "Hóa đơn & Tiện ích", icon: "receipt", type: "EXPENSE", color: "#FFC107" },
  { id: 5, userId: null, name: "Giải trí", icon: "movie", type: "EXPENSE", color: "#E91E63" },
  { id: 6, userId: null, name: "Học tập", icon: "school", type: "EXPENSE", color: "#3F51B5" },
  { id: 7, userId: null, name: "Khác", icon: "more_horiz", type: "EXPENSE", color: "#607D8B" },
  { id: 8, userId: null, name: "Lương", icon: "payments", type: "INCOME", color: "#4CAF50" },
  { id: 9, userId: null, name: "Thưởng", icon: "redeem", type: "INCOME", color: "#8BC34A" },
  { id: 10, userId: null, name: "Thu nhập khác", icon: "attach_money", type: "INCOME", color: "#009688" }
]);

// 4. Seed Collection: transactions (giao dịch mẫu + 2 bản nháp AI)
let tid = 1;
const exp = (ago, title, amount, cat, draft = false) => ({
  id: tid++,
  userId: 1,
  title: title,
  amount: amount,
  type: "EXPENSE",
  categoryId: cat,
  date: daysAgo(ago),
  note: draft ? "SpendMate AI Chatbot Draft" : "",
  isAiDraft: draft
});

db.transactions.insertMany([
  exp(0, "Ăn trưa cơm tấm", 45000, 1),
  exp(0, "Cà phê", 30000, 1),
  exp(1, "Grab đi làm", 65000, 2),
  exp(1, "Ăn tối với bạn", 180000, 1),
  exp(2, "Đổ xăng", 70000, 2),
  exp(3, "Mua sách lập trình", 220000, 6),
  exp(4, "Xem phim", 120000, 5),
  exp(5, "Bún chả", 55000, 1),
  exp(6, "Tiền điện", 450000, 4),
  exp(7, "Mua áo", 350000, 3),
  exp(8, "Trà sữa", 50000, 1),
  exp(9, "Internet", 220000, 4),
  exp(10, "Grab", 80000, 2),
  exp(12, "Siêu thị", 420000, 3),
  exp(2, "Grab về nhà", 60000, 2, true),
  exp(1, "Cà phê Highlands", 55000, 1, true),
  { id: tid++, userId: 1, title: "Lương tháng", amount: 15000000, type: "INCOME", categoryId: 8, date: firstOfMonth(0), note: "", isAiDraft: false },
  { id: tid++, userId: 1, title: "Lương tháng trước", amount: 15000000, type: "INCOME", categoryId: 8, date: firstOfMonth(1), note: "", isAiDraft: false },
  { id: tid++, userId: 1, title: "Thưởng dự án", amount: 2000000, type: "INCOME", categoryId: 9, date: daysAgo(35), note: "", isAiDraft: false }
]);

// 5. Seed Collection: budgets
db.budgets.insertMany([
  { id: 1, userId: 1, categoryId: 1, monthlyLimit: 3000000, month: thisMonth },
  { id: 2, userId: 1, categoryId: 2, monthlyLimit: 600000, month: thisMonth },
  { id: 3, userId: 1, categoryId: 3, monthlyLimit: 1000000, month: thisMonth },
  { id: 4, userId: 1, categoryId: 4, monthlyLimit: 900000, month: thisMonth },
  { id: 5, userId: 1, categoryId: 5, monthlyLimit: 400000, month: thisMonth },
  { id: 6, userId: 1, categoryId: 6, monthlyLimit: 500000, month: thisMonth }
]);

// 6. Seed Collection: savings_goals
db.savings_goals.insertMany([
  { id: 1, userId: 1, title: "Mua laptop", targetAmount: 20000000, currentAmount: 6500000, targetDate: "2027-06-30", icon: "laptop" },
  { id: 2, userId: 1, title: "Du lịch Đà Nẵng", targetAmount: 8000000, currentAmount: 3000000, targetDate: "2027-03-15", icon: "flight" },
  { id: 3, userId: 1, title: "Quỹ khẩn cấp", targetAmount: 30000000, currentAmount: 5000000, targetDate: "2027-12-31", icon: "savings" }
]);

// 7. Seed Collection: ai_rules
db.ai_rules.insertMany([
  { id: 1, userId: 1, keyword: "grab", categoryId: 2 },
  { id: 2, userId: 1, keyword: "cà phê", categoryId: 1 },
  { id: 3, userId: 1, keyword: "cơm", categoryId: 1 }
]);

// 8. Đánh Indexes tối ưu cho các truy vấn & tool AI (get_total_expenses, get_budget_status, find_transactions...)
db.users.createIndex({ email: 1 }, { unique: true });
db.transactions.createIndex({ userId: 1, date: -1, id: -1 });
db.transactions.createIndex({ userId: 1, categoryId: 1, date: -1 });
db.transactions.createIndex({ userId: 1, isAiDraft: 1 });
db.budgets.createIndex({ userId: 1, month: 1, categoryId: 1 }, { unique: true });
db.ai_rules.createIndex({ userId: 1, keyword: 1 }, { unique: true });

print("✅ Khởi tạo database spendmate_db thành công!");
