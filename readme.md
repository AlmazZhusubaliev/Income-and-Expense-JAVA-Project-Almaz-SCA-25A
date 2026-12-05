# Flexible Income & Expense Template Parser

A modular Java console application that parses unstructured financial transaction notes from an input file, normalizes currencies, handles incomplete or malformed entries gracefully, and generates a structured financial summary in an output file.

## Links
- [Presentation](https://canva.link/bdzt2ynnmprsf5g)
- [Video Walkthrough (20 min)](https://drive.google.com/file/d/1C2HjLwjBT2PKnOCmnByqymuMq1qol4oG/view?usp=sharing)

## Overview

### Design & Architecture
The project follows a modular design where each responsibility is separated into dedicated `static` helper functions (file I/O, direction detection, amount extraction, currency normalization and conversion, note extraction, entry validation, and report generation). This keeps the code readable, testable, and easy to extend.

### Challenges & Solutions
- **Unordered & Attached Tokens:** Amounts, signs, and currency symbols can appear anywhere in a line and may stick directly to numbers (e.g., `-4.50$`, `8500c.`). Solved by tokenizing/scanning characters carefully before stripping symbols and signs.
- **Missing or Invalid Fields:** Real-world notes often omit descriptions, directions, or currencies. Solved by assigning default values (`Uncategorized`), flagging ambiguous rows as `[UNKNOWN]`, and logging clear `[Warning: ...]` messages without crashing.
- **Floating-Point & Formatting Precision:** Financial totals require consistent decimal formatting and clear separation between raw amounts and converted base-currency values.

### Possible Improvements
- Support configurable exchange rates and custom user templates (e.g., `[TYPE] [AMOUNT] [CURRENCY] [NOTE]`) via a header line or config file.
- Add support for multi-line receipts and locale-specific decimal separators.
- Expand automated test coverage for extreme edge cases.

## Algorithms & Data Structures
- **Strings, Characters & Builders (`String`, `char`, `Character`, `StringBuilder`):** Used for case-insensitive keyword matching, character-by-character scanning (`isDigit`, `isLetter`), cleaning tokens, and building formatted report lines.
- **Arrays / Dynamic Lists (`ArrayList` / Arrays):** Used to store parsed transactions, currency aliases/exchange rates, and warning messages.
- **Linear Parsing & Aggregation:** Single-pass line processing combined with accumulation loops to compute total income, total outcome, net balance, and flagged/skipped entry counts.

## Project Structure
- `src` — Java source files containing modular functions (`>= 10` functions).
- `tests_all.txt` — At least 10 input/output test cases (and matching expected outputs) covering normal and edge cases.
- `README.md` — Project documentation and usage guide.

## How to Run

### Compile and Execute
```bash
javac -d out src/*.java
java -cp out Main tests_all.txt report_output.txt