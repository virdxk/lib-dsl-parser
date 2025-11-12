#!/usr/bin/env python3
"""
CLI интерфейс для парсера DSL управления библиотекой.
"""

import argparse
import json
import sys
from pathlib import Path

from src.lexer import Lexer
from src.parser import Parser


def main():
    """Главная функция CLI"""
    parser = argparse.ArgumentParser(
        description='Парсер DSL для управления библиотекой',
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Примеры использования:
  python main.py --in script.dsl --out result.json
  python main.py --in script.dsl
  echo 'ADD BOOK "Test" YEAR 2024 ISBN "123" GENRE fiction AUTHOR "Author" FROM "Country";' | python main.py
        """
    )
    
    parser.add_argument(
        '--in', '-i',
        dest='input_file',
        type=str,
        help='Входной файл со скриптом DSL (если не указан, читается из stdin)'
    )
    
    parser.add_argument(
        '--out', '-o',
        dest='output_file',
        type=str,
        help='Выходной файл для JSON результата (если не указан, выводится в stdout)'
    )
    
    parser.add_argument(
        '--pretty',
        action='store_true',
        help='Красивый вывод JSON с отступами'
    )
    
    args = parser.parse_args()
    
    # Чтение входных данных
    if args.input_file:
        try:
            with open(args.input_file, 'r', encoding='utf-8') as f:
                text = f.read()
        except FileNotFoundError:
            print(f"Ошибка: файл '{args.input_file}' не найден", file=sys.stderr)
            sys.exit(1)
        except Exception as e:
            print(f"Ошибка при чтении файла: {e}", file=sys.stderr)
            sys.exit(1)
    else:
        # Чтение из stdin
        text = sys.stdin.read()
    
    if not text.strip():
        print("Ошибка: входной текст пуст", file=sys.stderr)
        sys.exit(1)
    
    # Парсинг
    lexer = Lexer(text)
    parser = Parser(lexer)
    result = parser.parse()
    
    # Формирование JSON
    json_data = result.to_dict()
    
    if args.pretty:
        json_str = json.dumps(json_data, ensure_ascii=False, indent=2)
    else:
        json_str = json.dumps(json_data, ensure_ascii=False)
    
    # Вывод результата
    if args.output_file:
        try:
            with open(args.output_file, 'w', encoding='utf-8') as f:
                f.write(json_str)
            print(f"Результат сохранен в '{args.output_file}'", file=sys.stderr)
        except Exception as e:
            print(f"Ошибка при записи файла: {e}", file=sys.stderr)
            sys.exit(1)
    else:
        print(json_str)
    
    # Код возврата зависит от наличия ошибок
    if result.errors:
        sys.exit(1)
    else:
        sys.exit(0)


if __name__ == '__main__':
    main()

