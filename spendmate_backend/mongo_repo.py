import os
from typing import Any, Optional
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

    def _clean_doc(self, doc: Optional[dict[str, Any]]) -> Optional[dict[str, Any]]:
        if doc:
            doc.pop("_id", None)
        return doc

    def _next_id(self, collection_name: str) -> int:
        doc = self.db[collection_name].find_one(sort=[("id", -1)])
        if doc and "id" in doc and isinstance(doc["id"], (int, float)):
            return int(doc["id"]) + 1
        return 1

    # Users
    def get_user_by_email(self, email: str) -> Optional[dict[str, Any]]:
        if not email.strip():
            return None
        doc = self.db.users.find_one({"email": {"$regex": f"^{email.strip()}$", "$options": "i"}})
        return self._clean_doc(doc)

    def get_user_by_phone(self, phone: str) -> Optional[dict[str, Any]]:
        normalized = phone.strip()
        doc = self.db.users.find_one({"phoneNumber": normalized})
        return self._clean_doc(doc)

    def insert_user(self, user_data: dict[str, Any]) -> dict[str, Any]:
        if not user_data.get("id"):
            user_data["id"] = self._next_id("users")
        self.db.users.insert_one(user_data)
        return self._clean_doc(user_data)

    def login_or_register_phone(self, phone: str) -> dict[str, Any]:
        existing = self.get_user_by_phone(phone)
        if existing:
            return existing
        clean_phone = phone.strip()
        new_user = {
            "id": self._next_id("users"),
            "email": "",
            "password": "",
            "name": f"Người dùng {clean_phone[-4:] if len(clean_phone) >= 4 else clean_phone}",
            "phoneNumber": clean_phone,
            "authProvider": "PHONE"
        }
        return self.insert_user(new_user)

    def login_or_register_google(self, email: str, name: str) -> dict[str, Any]:
        clean_email = email.strip()
        existing = self.get_user_by_email(clean_email)
        if existing:
            return existing
        final_name = name.strip() or clean_email.split("@")[0]
        new_user = {
            "id": self._next_id("users"),
            "email": clean_email,
            "password": "",
            "name": final_name,
            "phoneNumber": "",
            "authProvider": "GOOGLE"
        }
        return self.insert_user(new_user)

    # Categories
    def get_categories(self, user_id: int = 1) -> list[dict[str, Any]]:
        docs = list(self.db.categories.find({"$or": [{"userId": None}, {"userId": user_id}]}))
        return self._clean(docs)

    def insert_category(self, cat_data: dict[str, Any]) -> dict[str, Any]:
        if not cat_data.get("id"):
            cat_data["id"] = self._next_id("categories")
        self.db.categories.insert_one(cat_data)
        return self._clean_doc(cat_data)

    # Transactions
    def get_transactions(self, user_id: int = 1) -> list[dict[str, Any]]:
        docs = list(self.db.transactions.find({"userId": user_id}).sort([("date", -1), ("id", -1)]))
        return self._clean(docs)

    def get_ai_draft_transactions(self, user_id: int = 1) -> list[dict[str, Any]]:
        docs = list(self.db.transactions.find({"userId": user_id, "isAiDraft": True}).sort([("date", -1), ("id", -1)]))
        return self._clean(docs)

    def insert_transaction(self, tx_data: dict[str, Any], user_id: int = 1) -> dict[str, Any]:
        if not tx_data.get("id"):
            tx_data["id"] = self._next_id("transactions")
        tx_data["userId"] = user_id
        self.db.transactions.insert_one(tx_data)
        return self._clean_doc(tx_data)

    def update_transaction(self, tx_id: int, tx_data: dict[str, Any], user_id: int = 1) -> Optional[dict[str, Any]]:
        tx_data["id"] = tx_id
        tx_data["userId"] = user_id
        self.db.transactions.replace_one({"id": tx_id, "userId": user_id}, tx_data, upsert=True)
        return self._clean_doc(tx_data)

    def delete_transaction(self, tx_id: int, user_id: int = 1) -> bool:
        res = self.db.transactions.delete_one({"id": tx_id, "userId": user_id})
        return res.deleted_count > 0

    # Budgets
    def get_budgets(self, month: str, user_id: int = 1) -> list[dict[str, Any]]:
        docs = list(self.db.budgets.find({"userId": user_id, "month": month}))
        return self._clean(docs)

    def insert_budget(self, budget_data: dict[str, Any], user_id: int = 1) -> dict[str, Any]:
        budget_data["userId"] = user_id
        cat_id = budget_data.get("categoryId")
        month = budget_data.get("month")
        existing = self.db.budgets.find_one({"userId": user_id, "categoryId": cat_id, "month": month})
        if existing:
            budget_data["id"] = existing.get("id", self._next_id("budgets"))
            self.db.budgets.replace_one({"_id": existing["_id"]}, budget_data)
        else:
            if not budget_data.get("id"):
                budget_data["id"] = self._next_id("budgets")
            self.db.budgets.insert_one(budget_data)
        return self._clean_doc(budget_data)

    # Savings Goals
    def get_savings_goals(self, user_id: int = 1) -> list[dict[str, Any]]:
        docs = list(self.db.savings_goals.find({"userId": user_id}))
        return self._clean(docs)

    def insert_savings_goal(self, goal_data: dict[str, Any], user_id: int = 1) -> dict[str, Any]:
        if not goal_data.get("id"):
            goal_data["id"] = self._next_id("savings_goals")
        goal_data["userId"] = user_id
        self.db.savings_goals.insert_one(goal_data)
        return self._clean_doc(goal_data)

    def update_savings_goal(self, goal_id: int, goal_data: dict[str, Any], user_id: int = 1) -> Optional[dict[str, Any]]:
        goal_data["id"] = goal_id
        goal_data["userId"] = user_id
        self.db.savings_goals.replace_one({"id": goal_id, "userId": user_id}, goal_data, upsert=True)
        return self._clean_doc(goal_data)

    def delete_savings_goal(self, goal_id: int, user_id: int = 1) -> bool:
        res = self.db.savings_goals.delete_one({"id": goal_id, "userId": user_id})
        return res.deleted_count > 0

    # AI Rules
    def get_ai_rules(self, user_id: int = 1) -> list[dict[str, Any]]:
        docs = list(self.db.ai_rules.find({"userId": user_id}))
        return self._clean(docs)

    def insert_ai_rule(self, rule_data: dict[str, Any], user_id: int = 1) -> dict[str, Any]:
        if not rule_data.get("id"):
            rule_data["id"] = self._next_id("ai_rules")
        rule_data["userId"] = user_id
        self.db.ai_rules.insert_one(rule_data)
        return self._clean_doc(rule_data)

    def delete_ai_rule(self, rule_id: int, user_id: int = 1) -> bool:
        res = self.db.ai_rules.delete_one({"id": rule_id, "userId": user_id})
        return res.deleted_count > 0

    # All data / Clear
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

    def clear_all_data(self, user_id: int = 1):
        self.db.transactions.delete_many({"userId": user_id})
        self.db.budgets.delete_many({"userId": user_id})
        self.db.savings_goals.delete_many({"userId": user_id})
        self.db.ai_rules.delete_many({"userId": user_id})


_default_repo: MongoRepository | None = None


def get_repo() -> MongoRepository:
    global _default_repo
    if _default_repo is None:
        _default_repo = MongoRepository()
    return _default_repo


def get_all(user_id: int = 1) -> dict[str, list[dict[str, Any]]]:
    return get_repo().get_all(user_id=user_id)
