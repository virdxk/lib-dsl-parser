"""
Лексический анализатор для DSL управления библиотекой.
Разбивает входной текст на токены.
"""

from enum import Enum
from typing import List, Optional, Tuple


class TokenType(Enum):
    """Типы токенов DSL"""
    # Ключевые слова
    ADD = "ADD"
    BOOK = "BOOK"
    REGISTER = "REGISTER"
    READER = "READER"
    BORROW = "BORROW"
    RETURN = "RETURN"
    LIST = "LIST"
    OVERDUE = "OVERDUE"
    YEAR = "YEAR"
    ISBN = "ISBN"
    GENRE = "GENRE"
    AUTHOR = "AUTHOR"
    FROM = "FROM"
    EMAIL = "EMAIL"
    TO = "TO"
    ON = "ON"
    UNTIL = "UNTIL"
    DATE = "DATE"
    
    # Литералы
    STRING = "STRING"
    INTEGER = "INTEGER"
    
    # Символы
    SEMICOLON = "SEMICOLON"  # ;
    
    # Служебные
    COMMENT = "COMMENT"
    NEWLINE = "NEWLINE"
    EOF = "EOF"
    UNKNOWN = "UNKNOWN"


class Token:
    """Токен с информацией о позиции"""
    def __init__(self, type: TokenType, value: str, line: int, column: int):
        self.type = type
        self.value = value
        self.line = line
        self.column = column
    
    def __repr__(self):
        return f"Token({self.type.name}, '{self.value}', {self.line}:{self.column})"


class Lexer:
    """Лексический анализатор"""
    
    KEYWORDS = {
        'add': TokenType.ADD,
        'book': TokenType.BOOK,
        'register': TokenType.REGISTER,
        'reader': TokenType.READER,
        'borrow': TokenType.BORROW,
        'return': TokenType.RETURN,
        'list': TokenType.LIST,
        'overdue': TokenType.OVERDUE,
        'year': TokenType.YEAR,
        'isbn': TokenType.ISBN,
        'genre': TokenType.GENRE,
        'author': TokenType.AUTHOR,
        'from': TokenType.FROM,
        'email': TokenType.EMAIL,
        'to': TokenType.TO,
        'on': TokenType.ON,
        'until': TokenType.UNTIL,
        'date': TokenType.DATE,
    }
    
    def __init__(self, text: str):
        self.text = text
        self.pos = 0
        self.line = 1
        self.column = 1
        self.tokens: List[Token] = []
    
    def current_char(self) -> Optional[str]:
        """Текущий символ"""
        if self.pos >= len(self.text):
            return None
        return self.text[self.pos]
    
    def peek_char(self, offset: int = 1) -> Optional[str]:
        """Следующий символ без перемещения позиции"""
        pos = self.pos + offset
        if pos >= len(self.text):
            return None
        return self.text[pos]
    
    def advance(self):
        """Переместить позицию вперед"""
        if self.current_char() == '\n':
            self.line += 1
            self.column = 1
        else:
            self.column += 1
        self.pos += 1
    
    def skip_whitespace(self):
        """Пропустить пробелы"""
        while self.current_char() and self.current_char() in ' \t\r':
            self.advance()
    
    def skip_comment(self):
        """Пропустить комментарий (// до конца строки)"""
        if self.current_char() == '/' and self.peek_char() == '/':
            while self.current_char() and self.current_char() != '\n':
                self.advance()
            if self.current_char() == '\n':
                self.advance()
    
    def read_string(self) -> str:
        """Прочитать строковый литерал в кавычках"""
        quote = self.current_char()
        self.advance()  # Пропустить открывающую кавычку
        
        value = ""
        while self.current_char() and self.current_char() != quote:
            if self.current_char() == '\\' and self.peek_char() == quote:
                # Экранированная кавычка
                value += quote
                self.advance()
                self.advance()
            else:
                value += self.current_char()
                self.advance()
        
        if self.current_char() == quote:
            self.advance()  # Пропустить закрывающую кавычку
        
        return value
    
    def read_number(self) -> Tuple[str, TokenType]:
        """Прочитать число"""
        value = ""
        while self.current_char() and self.current_char().isdigit():
            value += self.current_char()
            self.advance()
        return value, TokenType.INTEGER
    
    def read_identifier(self) -> str:
        """Прочитать идентификатор или ключевое слово"""
        value = ""
        while self.current_char() and (self.current_char().isalnum() or self.current_char() == '_'):
            value += self.current_char()
            self.advance()
        return value
    
    def tokenize(self) -> List[Token]:
        """Разбить текст на токены"""
        self.tokens = []
        
        while self.pos < len(self.text):
            # Пропустить пробелы
            self.skip_whitespace()
            
            if not self.current_char():
                break
            
            # Комментарии
            if self.current_char() == '/' and self.peek_char() == '/':
                self.skip_comment()
                continue
            
            # Новая строка
            if self.current_char() == '\n':
                self.advance()
                continue
            
            # Строковый литерал
            if self.current_char() in '"\'':
                start_line = self.line
                start_col = self.column
                value = self.read_string()
                self.tokens.append(Token(TokenType.STRING, value, start_line, start_col))
                continue
            
            # Число
            if self.current_char().isdigit():
                start_line = self.line
                start_col = self.column
                value, token_type = self.read_number()
                self.tokens.append(Token(token_type, value, start_line, start_col))
                continue
            
            # Идентификатор или ключевое слово
            if self.current_char().isalpha() or self.current_char() == '_':
                start_line = self.line
                start_col = self.column
                value = self.read_identifier()
                
                # Проверить, является ли ключевым словом
                keyword = value.lower()
                if keyword in self.KEYWORDS:
                    self.tokens.append(Token(self.KEYWORDS[keyword], value, start_line, start_col))
                else:
                    self.tokens.append(Token(TokenType.UNKNOWN, value, start_line, start_col))
                continue
            
            # Символы
            if self.current_char() == ';':
                self.tokens.append(Token(TokenType.SEMICOLON, ';', self.line, self.column))
                self.advance()
                continue
            
            # Неизвестный символ
            start_line = self.line
            start_col = self.column
            char = self.current_char()
            self.tokens.append(Token(TokenType.UNKNOWN, char, start_line, start_col))
            self.advance()
        
        # Добавить EOF
        self.tokens.append(Token(TokenType.EOF, '', self.line, self.column))
        
        return self.tokens

