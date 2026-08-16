# AI Expense Manager

An AI-powered personal expense management application built with Java 21, Maven, JDBC, MySQL, Flyway, and the Gemini API.

The application provides a console-based interface for managing income, expenses, budgets, financial reports, analytics, transaction search, exports, and AI-powered spending insights.

## Features

### Authentication & User Management
- User registration and login
- Secure password hashing using PBKDF2
- Profile viewing and updating
- Currency and timezone configuration
- Password change
- Logout

### Income & Expense Management
- Record income transactions
- Record expense transactions
- Categorize transactions
- View transaction history
- Track total income and expenses
- Calculate current balance

### Budget Management
- Create budgets
- Manage budget categories
- Track spending against budgets
- View budget status

### Reports
- Monthly reports
- Yearly reports
- Category-wise expense reports
- Income vs. expense reports
- Savings rate calculation

### Search & Filtering
Transactions can be filtered using:
- Date range
- Category
- Minimum amount
- Maximum amount
- Keyword
- Transaction type

Sorting is supported by:
- Date
- Amount
- Category

Both ascending and descending ordering are supported.

### Analytics
- Total expense
- Average daily expense
- Top spending categories
- Monthly spending trends

### Export
Financial data can be exported as:
- Transactions CSV
- Transactions PDF
- Monthly report CSV
- Monthly report PDF

### AI Spending Insights

The application integrates the Gemini API to generate spending insights based on recent transaction data.

The AI assistant provides:
- Spending summary
- Biggest spending areas
- Practical spending suggestions
- Budget warnings

The Gemini API key is supplied through an environment variable and is not stored in source control.

## Technology Stack

- Java 21
- Maven
- JDBC
- MySQL 8
- HikariCP
- Flyway
- Gemini API
- SLF4J
- Logback
- PDFBox
- JUnit 5
- AssertJ

## Architecture

The project follows a modular monolith architecture with clear separation between presentation, application, domain, and infrastructure layers.

```text
presentation
     |
     v
application
     |
     v
domain
     |
     v
infrastructure
     |
     +---- MySQL
     |
     +---- Gemini API