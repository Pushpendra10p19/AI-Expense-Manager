package com.pushpendra.expensemanager.presentation.cli;
import com.pushpendra.expensemanager.application.command.*; import com.pushpendra.expensemanager.application.query.TransactionSearchQuery; import com.pushpendra.expensemanager.application.service.*; import com.pushpendra.expensemanager.domain.enums.*; import com.pushpendra.expensemanager.domain.exception.DomainException; import java.time.YearMonth;
/** Presentation adapter: catches all expected domain failures so the CLI never terminates on invalid user input. */
public final class ConsoleApplication { private final ConsoleInput input=new ConsoleInput(); private final ConsoleSession session=new ConsoleSession(); private final UserApplicationService users; private final CategoryApplicationService categories; private final TransactionApplicationService transactions; private final BudgetApplicationService budgets; private final ReportApplicationService reportsService; private final AnalyticsApplicationService analyticsService; private final GeminiAiApplicationService geminiService; private final DashboardApplicationService dashboardService; private final ExportApplicationService exportService;
 public ConsoleApplication(UserApplicationService users,CategoryApplicationService categories,TransactionApplicationService transactions,BudgetApplicationService budgets,ReportApplicationService reportsService,AnalyticsApplicationService analyticsService,GeminiAiApplicationService geminiService,DashboardApplicationService dashboardService,ExportApplicationService exportService){this.users=users;this.categories=categories;this.transactions=transactions;this.budgets=budgets;this.reportsService=reportsService;this.analyticsService=analyticsService;this.geminiService=geminiService;this.dashboardService=dashboardService;this.exportService=exportService;}
 public void run(){while(true){try{if(!session.authenticated())authenticationMenu();else dashboard();}catch(DomainException e){System.out.println("Request could not be completed: "+e.getMessage());}catch(Exception e){System.out.println("An unexpected error occurred. Please try again.");}}}
 private void authenticationMenu(){System.out.println("\nAI Expense Manager\n1. Register\n2. Login\n3. Exit");switch(input.choice("Choose",1,3)){case 1->{var u=users.create(new CreateUserCommand(input.required("Email"),input.required("Password (12+ chars)"),input.required("Display name"),"INR",input.required("Timezone")));session.start(u);System.out.println("Registered and signed in.");}case 2->{session.start(users.login(input.required("Email"),input.required("Password")));System.out.println("Signed in.");}case 3->System.exit(0);}}
 private void dashboard(){var u=session.user().orElseThrow(); var d=dashboardService.currentMonth(u.id()); System.out.println("\nDashboard\nIncome: "+d.totalIncome()+"\nExpense: "+d.totalExpense()+"\nBalance: "+d.balance()+"\nRecent transactions: "+d.recentTransactions().size()+"\nBudgets: "+d.budgets().size()+"\n1. Category\n2. Income\n3. Expense\n4. Budget\n5. Reports\n6. AI\n7. Settings\n8. Search\n9. Analytics\n10. Export\n11. Logout");switch(input.choice("Choose",1,11)){case 1->category();case 2->transaction(TransactionType.INCOME);case 3->transaction(TransactionType.EXPENSE);case 4->budget();case 5->reports();case 6->ai();case 7->settings();case 8->search();case 9->analytics();case 10->exports();case 11->{session.clear();System.out.println("Signed out.");}}}
 private void reports(){var u=session.user().orElseThrow();System.out.println("\nReports\n1. Monthly\n2. Yearly\n3. Category-wise\n4. Income vs Expense\n5. Back");switch(input.choice("Choose",1,5)){case 1->{var month=YearMonth.parse(input.required("Month (YYYY-MM)"));System.out.println(reportsService.monthly(u.id(),month));}case 2->{int year=Integer.parseInt(input.required("Year"));reportsService.yearly(u.id(),year).forEach(System.out::println);}case 3->{var month=YearMonth.parse(input.required("Month (YYYY-MM)"));reportsService.categoryExpenses(u.id(),month).forEach(System.out::println);}case 4->{var month=YearMonth.parse(input.required("Month (YYYY-MM)"));System.out.println(reportsService.incomeVsExpense(u.id(),month));}default->{}}}
 private void settings(){var u=session.user().orElseThrow();System.out.println("\nSettings\n1. View profile\n2. Update profile\n3. Change password\n4. Back");switch(input.choice("Choose",1,4)){case 1->System.out.println("Profile: "+u);case 2->{var updated=users.updateProfile(u.id(),input.required("Display name"),input.required("Currency code"),input.required("Timezone"));session.start(updated);System.out.println("Profile updated.");}case 3->{users.changePassword(u.id(),input.required("Current password"),input.required("New password (12+ chars)"));System.out.println("Password changed.");}default->{}}}
 private void category(){var u=session.user().orElseThrow();System.out.println("\nCategory\n1. Add\n2. Update\n3. Delete\n4. List\n5. Back");switch(input.choice("Choose",1,5)){case 1->{var type=input.choice("1 Income, 2 Expense",1,2)==1?CategoryType.INCOME:CategoryType.EXPENSE;System.out.println(categories.create(new CreateCategoryCommand(u.id(),input.required("Category name"),type,null,null,null)));}case 2->{long id=Long.parseLong(input.required("Category ID"));var type=input.choice("1 Income, 2 Expense",1,2)==1?CategoryType.INCOME:CategoryType.EXPENSE;System.out.println(categories.update(u.id(),id,input.required("New name"),type));}case 3->{categories.delete(u.id(),Long.parseLong(input.required("Category ID")));System.out.println("Category deleted.");}case 4->categories.list(u.id()).forEach(System.out::println);default->{}}}
 private void transaction(TransactionType type){if(type==TransactionType.INCOME){income();return;}expense();}
 private void expense(){var u=session.user().orElseThrow();System.out.println("\nExpense\n1. Add\n2. Update\n3. Delete\n4. View\n5. List\n6. Back");switch(input.choice("Choose",1,6)){case 1->{long c=Long.parseLong(input.required("Expense category ID"));System.out.println(transactions.record(new RecordTransactionCommand(u.id(),c,TransactionType.EXPENSE,input.amount("Amount"),"INR",input.date("Expense date"),input.required("Payment method"),input.required("Description"),TransactionSource.MANUAL)));}case 2->{long id=Long.parseLong(input.required("Expense ID"));long c=Long.parseLong(input.required("Expense category ID"));System.out.println(transactions.updateExpense(u.id(),id,c,input.amount("Amount"),input.date("Expense date"),input.required("Payment method"),input.required("Description")));}case 3->{transactions.deleteExpense(u.id(),Long.parseLong(input.required("Expense ID")));System.out.println("Expense deleted.");}case 4->System.out.println(transactions.expenseById(u.id(),Long.parseLong(input.required("Expense ID"))));case 5->transactions.listExpenses(u.id()).forEach(System.out::println);default->{}}}
 private void income(){var u=session.user().orElseThrow();System.out.println("\nIncome\n1. Add\n2. Update\n3. Delete\n4. View\n5. List\n6. Back");switch(input.choice("Choose",1,6)){case 1->{long c=Long.parseLong(input.required("Income category ID (Salary, Business, Freelancing, Investment, Rental Income, Interest, Other)"));System.out.println(transactions.record(new RecordTransactionCommand(u.id(),c,TransactionType.INCOME,input.amount("Amount"),"INR",input.date("Income date"),input.required("Income source"),input.required("Description"),TransactionSource.MANUAL)));}case 2->{long id=Long.parseLong(input.required("Income ID"));long c=Long.parseLong(input.required("Income category ID"));System.out.println(transactions.updateIncome(u.id(),id,c,input.amount("Amount"),"INR",input.date("Income date"),input.required("Income source"),input.required("Description")));}case 3->{transactions.deleteIncome(u.id(),Long.parseLong(input.required("Income ID")));System.out.println("Income deleted.");}case 4->System.out.println(transactions.incomeById(u.id(),Long.parseLong(input.required("Income ID"))));case 5->transactions.listIncome(u.id()).forEach(System.out::println);default->{}}}
 private void budget(){var u=session.user().orElseThrow();System.out.println("\nBudget\n1. Create\n2. Update\n3. View\n4. Delete\n5. List (with spend, remaining, utilization)\n6. Status of one budget\n7. Back");switch(input.choice("Choose",1,7)){case 1->{long c=Long.parseLong(input.required("Expense category ID"));System.out.println(budgets.create(new CreateBudgetCommand(u.id(),c,YearMonth.parse(input.required("Month (YYYY-MM)")),input.amount("Monthly limit"),"INR")));}case 2->System.out.println(budgets.update(u.id(),Long.parseLong(input.required("Budget ID")),input.amount("New monthly limit")));case 3->System.out.println(budgets.view(u.id(),Long.parseLong(input.required("Budget ID"))));case 4->{budgets.delete(u.id(),Long.parseLong(input.required("Budget ID")));System.out.println("Budget deleted.");}case 5->{var statuses=budgets.list(u.id());if(statuses.isEmpty())System.out.println("No budgets yet.");else statuses.forEach(System.out::println);}case 6->System.out.println(budgets.status(u.id(),Long.parseLong(input.required("Budget ID"))));default->{}}}

  private void ai(){
    var u=session.user().orElseThrow();
    System.out.println("\nAI Assistant\n1. Spending insight (last N days)\n2. Back");
    switch(input.choice("Choose",1,2)){
      case 1->{
        int days=input.choice("Days (1-365)",1,365);
        try {
          System.out.println("\n"+geminiService.spendingInsight(u.id(),days));
        } catch(Exception e) {
          System.out.println("AI request could not be completed: "+e.getMessage());
        }
      }
      default->{}
    }
  }

  private void search(){
    var u=session.user().orElseThrow();
    System.out.println("\nSearch & Filter");
    var from=java.time.LocalDate.parse(input.required("From date (YYYY-MM-DD)"));
    var to=java.time.LocalDate.parse(input.required("To date (YYYY-MM-DD)"));
    var categoryText=input.optional("Category ID (blank for all)");
    var minText=input.optional("Minimum amount (blank for all)");
    var maxText=input.optional("Maximum amount (blank for all)");
    var keyword=input.optional("Keyword (blank for all)");
    var typeChoice=input.choice("Type: 1 All, 2 Income, 3 Expense",1,3);
    var sortChoice=input.choice("Sort: 1 Date, 2 Amount, 3 Category",1,3);
    var orderChoice=input.choice("Order: 1 Ascending, 2 Descending",1,2);
    Long categoryId=parseOptionalLong("Category ID", categoryText);
    java.math.BigDecimal minAmount=parseOptionalDecimal("Minimum amount", minText);
    java.math.BigDecimal maxAmount=parseOptionalDecimal("Maximum amount", maxText);
    var type=switch(typeChoice){case 2->TransactionType.INCOME;case 3->TransactionType.EXPENSE;default->null;};
    var sort=switch(sortChoice){case 2->TransactionSearchQuery.SortField.AMOUNT;case 3->TransactionSearchQuery.SortField.CATEGORY;default->TransactionSearchQuery.SortField.DATE;};
    var query=new TransactionSearchQuery(u.id(),from,to,categoryId,minAmount,maxAmount,keyword,type,sort,orderChoice==1);
    var results=transactions.search(query);
    if(results.isEmpty())System.out.println("No matching transactions."); else results.forEach(System.out::println);
  }

  private Long parseOptionalLong(String label, String text){
    if(text==null || text.isBlank()) return null;
    try {
      long value=Long.parseLong(text);
      if(value<=0) throw new NumberFormatException();
      return value;
    } catch(NumberFormatException e){
      throw new DomainException(label+" must be a positive number or left blank.");
    }
  }

  private java.math.BigDecimal parseOptionalDecimal(String label, String text){
    if(text==null || text.isBlank()) return null;
    try {
      var value=new java.math.BigDecimal(text);
      if(value.signum()<0) throw new NumberFormatException();
      return value;
    } catch(NumberFormatException e){
      throw new DomainException(label+" must be a non-negative number or left blank.");
    }
  }

  private void exports(){
    var u=session.user().orElseThrow();
    System.out.println("\nExport\n1. Transactions CSV\n2. Transactions PDF\n3. Monthly report CSV\n4. Monthly report PDF\n5. Back");
    switch(input.choice("Choose",1,5)){
      case 1->{var from=java.time.LocalDate.parse(input.required("From date (YYYY-MM-DD)"));var to=java.time.LocalDate.parse(input.required("To date (YYYY-MM-DD)"));var path=input.required("Output file path");System.out.println("Exported: "+exportService.exportTransactionsCsv(u.id(),from,to,java.nio.file.Path.of(path)));}
      case 2->{var from=java.time.LocalDate.parse(input.required("From date (YYYY-MM-DD)"));var to=java.time.LocalDate.parse(input.required("To date (YYYY-MM-DD)"));var path=input.required("Output file path");System.out.println("Exported: "+exportService.exportTransactionsPdf(u.id(),from,to,java.nio.file.Path.of(path)));}
      case 3->{var month=YearMonth.parse(input.required("Month (YYYY-MM)"));var path=input.required("Output file path");System.out.println("Exported: "+exportService.exportMonthlyReportCsv(u.id(),month,java.nio.file.Path.of(path)));}
      case 4->{var month=YearMonth.parse(input.required("Month (YYYY-MM)"));var path=input.required("Output file path");System.out.println("Exported: "+exportService.exportMonthlyReportPdf(u.id(),month,java.nio.file.Path.of(path)));}
      default->{}
    }
  }

  private void analytics(){
    var u=session.user().orElseThrow();
    System.out.println("\nExpense Analytics");
    var from=YearMonth.parse(input.required("From month (YYYY-MM)"));
    var to=YearMonth.parse(input.required("To month (YYYY-MM)"));
    var a=analyticsService.expenseAnalytics(u.id(),from,to);
    System.out.println("Total expense: "+a.totalExpense());
    System.out.println("Average daily expense: "+a.averageDailyExpense());
    System.out.println("Top categories:");
    a.topCategories().forEach(System.out::println);
    System.out.println("Monthly spending trend:");
    a.monthlySpendingTrend().forEach((month,amount)->System.out.println(month+" -> "+amount));
  }
}
