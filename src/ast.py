"""
Абстрактное синтаксическое дерево (AST) для DSL управления библиотекой.
Определяет узлы для всех типов команд.
"""

from dataclasses import dataclass
from typing import List, Optional, Union
from enum import Enum


class StatementType(Enum):
    """Типы операторов"""
    ADD_BOOK = "AddBookStmt"
    REGISTER_READER = "RegisterReaderStmt"
    BORROW = "BorrowStmt"
    RETURN = "ReturnStmt"
    LIST_OVERDUE = "ListOverdueStmt"


@dataclass
class AddBookStmt:
    """Добавление книги с автором и жанром"""
    title: str
    year: int
    isbn: str
    genre: str
    author_name: str
    author_country: str
    
    def to_dict(self):
        return {
            "type": StatementType.ADD_BOOK.value,
            "title": self.title,
            "year": self.year,
            "isbn": self.isbn,
            "genre": self.genre,
            "authorName": self.author_name,
            "authorCountry": self.author_country
        }


@dataclass
class RegisterReaderStmt:
    """Регистрация читателя"""
    full_name: str
    email: str
    
    def to_dict(self):
        return {
            "type": StatementType.REGISTER_READER.value,
            "fullName": self.full_name,
            "email": self.email
        }


@dataclass
class BorrowStmt:
    """Выдача книги"""
    isbn: str
    reader_name: str
    borrow_date: str
    return_due: str
    
    def to_dict(self):
        return {
            "type": StatementType.BORROW.value,
            "isbn": self.isbn,
            "readerName": self.reader_name,
            "borrowDate": self.borrow_date,
            "returnDue": self.return_due
        }


@dataclass
class ReturnStmt:
    """Возврат книги"""
    isbn: str
    reader_name: str
    return_date: str
    
    def to_dict(self):
        return {
            "type": StatementType.RETURN.value,
            "isbn": self.isbn,
            "readerName": self.reader_name,
            "returnDate": self.return_date
        }


@dataclass
class ListOverdueStmt:
    """Запрос отчёта по просроченным возвратам"""
    
    def to_dict(self):
        return {
            "type": StatementType.LIST_OVERDUE.value
        }


# Тип для всех операторов
Statement = Union[AddBookStmt, RegisterReaderStmt, BorrowStmt, ReturnStmt, ListOverdueStmt]


@dataclass
class ParseError:
    """Ошибка парсинга"""
    line: int
    column: int
    message: str
    
    def to_dict(self):
        return {
            "line": self.line,
            "column": self.column,
            "message": self.message
        }


@dataclass
class ParseResult:
    """Результат парсинга"""
    statements: List[Statement]
    errors: List[ParseError]
    
    def to_dict(self):
        return {
            "statements": [stmt.to_dict() for stmt in self.statements],
            "errors": [err.to_dict() for err in self.errors]
        }

