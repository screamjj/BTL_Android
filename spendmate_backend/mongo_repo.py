import os
from typing import Any
from dotenv import load_dotenv
from pymongo import MongoClient
from pymongo.errors import PyMongoError

load_dotenv()


class MongoRepository:
    def __init__(self, uri: str | None = None, db_name: str | None = None):
        self.uri = uri or os.environ.get("MONGO_URI", "")
        self.db_name = db_name or os.environ.get("MONGO_DB_NAME", "spendmate_db")
        if not self.uri:
            raise ValueError("Thiếu biến môi trường MONGO_URI trong file .env")

        self.client = MongoClient(self.uri, serverSelectionTimeoutMS=5000)
        self.db = self.client[self.db_name]

    def ping(self) -> bool:
        """Kiểm tra kết nối tới MongoDB Atlas."""
        self.client.admin.command("ping")
        return True

    def _clean(self, docs: list[dict[str, Any]]) -> list[dict[str, Any]]:
        """Loại bỏ _id (ObjectId) để trả về JSON sạch khớp với Entity Android."""
        for doc in docs:
            doc.pop("_id", None)
        return docs

    def get_all(self, user_id: int = 1) -> dict[str, list[dict[str, Any]]]:
        """Lấy toàn bộ dữ liệu thật từ MongoDB Atlas theo user_id."""
        try:
            users = self._clean(list(self.db.users.find({"id": user_id})))
            categories = self._clean(
                list(self.db.categories.find({"$or": [{"userId": None}, {"userId": user_id}]}))
            )
            transactions = self._clean(
                list(self.db.transactions.find({"userId": user_id}).sort([("date", -1), ("id", -1)]))
            )
            budgets = self._clean(list(self.db.budgets.find({"userId": user_id})))
            savings_goals = self._clean(list(self.db.savings_goals.find({"userId": user_id})))
            ai_rules = self._clean(list(self.db.ai_rules.find({"userId": user_id})))

            return {
                "users": users,
                "categories": categories,
                "transactions": transactions,
                "budgets": budgets,
                "savings_goals": savings_goals,
                "ai_rules": ai_rules,
            }
        except PyMongoError as e:
            raise RuntimeError(f"Lỗi truy vấn MongoDB Atlas: {e}") from e


# Khởi tạo sẵn instance dùng chung và hàm get_all() ở cấp module để gọi nhanh từ App Shell
_default_repo: MongoRepository | None = None


def get_repo() -> MongoRepository:
    global _default_repo
    if _default_repo is None:
        _default_repo = MongoRepository()
    return _default_repo


def get_all(user_id: int = 1) -> dict[str, list[dict[str, Any]]]:
    return get_repo().get_all(user_id=user_id)


if __name__ == "__main__":
    # Chạy trực tiếp file để smoke test kết nối & get_all()
    repo = get_repo()
    print("Ping Atlas:", repo.ping())
    data = repo.get_all(user_id=1)
    for col_name, items in data.items():
        print(f"- {col_name}: {len(items)} bản ghi")
