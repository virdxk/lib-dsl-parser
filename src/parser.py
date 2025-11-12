"""
Синтаксический анализатор для DSL управления библиотекой.
Строит AST из токенов.
"""

from typing import List, Optional
from .lexer import Lexer, Token, TokenType
from .ast import (
    AddBookStmt, RegisterReaderStmt, BorrowStmt, ReturnStmt, ListOverdueStmt,
    ParseError, ParseResult, Statement
)


class Parser:
    """Парсер DSL"""
    
    def __init__(self, lexer: Lexer):
        self.lexer = lexer
        self.tokens: List[Token] = []
        self.current = 0
        self.errors: List[ParseError] = []
    
    def parse(self) -> ParseResult:
        """Парсинг всего текста"""
        self.tokens = self.lexer.tokenize()
        self.current = 0
        self.errors = []
        
        statements: List[Statement] = []
        
        while not self.is_at_end():
            # Пропустить комментарии и пустые строки
            if self.check(TokenType.COMMENT) or self.check(TokenType.NEWLINE):
                self.advance()
                continue
            
            try:
                stmt = self.parse_statement()
                if stmt:
                    statements.append(stmt)
            except ParseException as e:
                self.errors.append(ParseError(
                    line=e.line,
                    column=e.column,
                    message=e.message
                ))
                # Попытаться восстановиться, пропустив до следующей точки с запятой
                self.synchronize()
        
        return ParseResult(statements=statements, errors=self.errors)
    
    def parse_statement(self) -> Optional[Statement]:
        """Парсинг одного оператора"""
        if self.match(TokenType.ADD):
            return self.parse_add_book()
        elif self.match(TokenType.REGISTER):
            return self.parse_register_reader()
        elif self.match(TokenType.BORROW):
            return self.parse_borrow()
        elif self.match(TokenType.RETURN):
            return self.parse_return()
        elif self.match(TokenType.LIST):
            return self.parse_list_overdue()
        else:
            if not self.is_at_end():
                token = self.peek()
                raise ParseException(
                    f"Unexpected token: {token.value}",
                    token.line,
                    token.column
                )
            return None
    
    def parse_add_book(self) -> AddBookStmt:
        """Парсинг команды ADD BOOK"""
        # ADD BOOK
        self.consume(TokenType.BOOK, "Expected 'BOOK' after 'ADD'")
        
        # Название книги
        title = self.consume_string("Expected book title")
        
        # YEAR
        self.consume(TokenType.YEAR, "Expected 'YEAR'")
        year_str = self.consume(TokenType.INTEGER, "Expected year number")
        year = int(year_str.value)
        
        # ISBN
        self.consume(TokenType.ISBN, "Expected 'ISBN'")
        isbn = self.consume_string("Expected ISBN")
        
        # GENRE
        self.consume(TokenType.GENRE, "Expected 'GENRE'")
        genre = self.consume_string_or_identifier("Expected genre")
        
        # AUTHOR
        self.consume(TokenType.AUTHOR, "Expected 'AUTHOR'")
        author_name = self.consume_string("Expected author name")
        
        # FROM
        self.consume(TokenType.FROM, "Expected 'FROM' after 'AUTHOR'")
        author_country = self.consume_string("Expected author country")
        
        # Точка с запятой
        self.consume(TokenType.SEMICOLON, "Expected ';' at end of statement")
        
        return AddBookStmt(
            title=title,
            year=year,
            isbn=isbn,
            genre=genre.lower(),  # Нормализация жанра
            author_name=author_name,
            author_country=author_country
        )
    
    def parse_register_reader(self) -> RegisterReaderStmt:
        """Парсинг команды REGISTER READER"""
        # REGISTER READER
        self.consume(TokenType.READER, "Expected 'READER' after 'REGISTER'")
        
        # Имя читателя
        full_name = self.consume_string("Expected reader name")
        
        # EMAIL
        self.consume(TokenType.EMAIL, "Expected 'EMAIL'")
        email = self.consume_string("Expected email address")
        
        # Точка с запятой
        self.consume(TokenType.SEMICOLON, "Expected ';' at end of statement")
        
        return RegisterReaderStmt(
            full_name=full_name,
            email=email.strip().lower()  # Нормализация email
        )
    
    def parse_borrow(self) -> BorrowStmt:
        """Парсинг команды BORROW"""
        # BORROW ISBN
        self.consume(TokenType.ISBN, "Expected 'ISBN' after 'BORROW'")
        isbn = self.consume_string("Expected ISBN")
        
        # TO
        self.consume(TokenType.TO, "Expected 'TO'")
        reader_name = self.consume_string("Expected reader name")
        
        # ON
        self.consume(TokenType.ON, "Expected 'ON'")
        borrow_date = self.consume_string("Expected borrow date")
        
        # UNTIL
        self.consume(TokenType.UNTIL, "Expected 'UNTIL'")
        return_due = self.consume_string("Expected return due date")
        
        # Точка с запятой
        self.consume(TokenType.SEMICOLON, "Expected ';' at end of statement")
        
        return BorrowStmt(
            isbn=isbn,
            reader_name=reader_name,
            borrow_date=borrow_date,
            return_due=return_due
        )
    
    def parse_return(self) -> ReturnStmt:
        """Парсинг команды RETURN"""
        # RETURN ISBN
        self.consume(TokenType.ISBN, "Expected 'ISBN' after 'RETURN'")
        isbn = self.consume_string("Expected ISBN")
        
        # FROM
        self.consume(TokenType.FROM, "Expected 'FROM'")
        reader_name = self.consume_string("Expected reader name")
        
        # DATE
        self.consume(TokenType.DATE, "Expected 'DATE'")
        return_date = self.consume_string("Expected return date")
        
        # Точка с запятой
        self.consume(TokenType.SEMICOLON, "Expected ';' at end of statement")
        
        return ReturnStmt(
            isbn=isbn,
            reader_name=reader_name,
            return_date=return_date
        )
    
    def parse_list_overdue(self) -> ListOverdueStmt:
        """Парсинг команды LIST OVERDUE"""
        # LIST OVERDUE
        self.consume(TokenType.OVERDUE, "Expected 'OVERDUE' after 'LIST'")
        
        # Точка с запятой
        self.consume(TokenType.SEMICOLON, "Expected ';' at end of statement")
        
        return ListOverdueStmt()
    
    def consume_string(self, message: str) -> str:
        """Потребовать строковый литерал"""
        token = self.consume(TokenType.STRING, message)
        return token.value.strip()  # Нормализация - обрезка пробелов
    
    def consume_string_or_identifier(self, message: str) -> str:
        """Потребовать строковый литерал или идентификатор"""
        if self.check(TokenType.STRING):
            token = self.advance()
            return token.value.strip().lower()
        elif self.check(TokenType.UNKNOWN) or self.peek().value.isalnum():
            token = self.advance()
            return token.value.lower()
        else:
            raise ParseException(message, self.peek().line, self.peek().column)
    
    def consume(self, token_type: TokenType, message: str) -> Token:
        """Потребовать токен определенного типа"""
        if self.check(token_type):
            return self.advance()
        
        token = self.peek()
        raise ParseException(
            f"{message}. Got: {token.value}",
            token.line,
            token.column
        )
    
    def match(self, *token_types: TokenType) -> bool:
        """Проверить и потребовать токен, если совпадает"""
        for token_type in token_types:
            if self.check(token_type):
                self.advance()
                return True
        return False
    
    def check(self, token_type: TokenType) -> bool:
        """Проверить тип текущего токена"""
        if self.is_at_end():
            return False
        return self.peek().type == token_type
    
    def advance(self) -> Token:
        """Переместиться к следующему токену"""
        if not self.is_at_end():
            self.current += 1
        return self.previous()
    
    def is_at_end(self) -> bool:
        """Проверить, достигнут ли конец"""
        return self.peek().type == TokenType.EOF
    
    def peek(self) -> Token:
        """Текущий токен"""
        return self.tokens[self.current]
    
    def previous(self) -> Token:
        """Предыдущий токен"""
        return self.tokens[self.current - 1]
    
    def synchronize(self):
        """Восстановление после ошибки - пропуск до следующей точки с запятой"""
        self.advance()
        
        while not self.is_at_end():
            if self.previous().type == TokenType.SEMICOLON:
                return
            
            if self.peek().type in [
                TokenType.ADD, TokenType.REGISTER, TokenType.BORROW,
                TokenType.RETURN, TokenType.LIST
            ]:
                return
            
            self.advance()


class ParseException(Exception):
    """Исключение при парсинге"""
    def __init__(self, message: str, line: int, column: int):
        super().__init__(message)
        self.message = message
        self.line = line
        self.column = column

