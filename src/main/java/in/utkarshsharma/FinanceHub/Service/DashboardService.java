package in.utkarshsharma.FinanceHub.Service;

import in.utkarshsharma.FinanceHub.DTO.ExpenseDTO;
import in.utkarshsharma.FinanceHub.DTO.IncomeDTO;
import in.utkarshsharma.FinanceHub.DTO.RecentTransactionDTO;
import in.utkarshsharma.FinanceHub.Entity.ProfileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Stream.concat;

@Service
@RequiredArgsConstructor
public class DashboardService {

    // when user opens the app we need one screen showing latest expenses income and mixed "Recent Transaction" list
    // without dashboard we got to call multiple endpoints

    private final ProfileService profileService;
    private final IncomeService incomeService;
    private final ExpenseService expenseService;

    /* fetch the user
       Value type as Object because it can store anything list, text, number
       linkedHashMap keeps things in order
       5 latest incomes/expenses of the current user
       why the DTO? -> a user 5 latest incomes hold IncomeDTO object and exp hold ExpenseDTO object
       Java can hold onto only one cant put both in one List so a third DTO
       and based on type it will decide */
    public Map<String, Object> getDashboardData(){
        ProfileEntity profile = profileService.getCurrentProfile();
        Map<String,Object> returnValue = new LinkedHashMap<>();
        List<IncomeDTO> latestIncomes = incomeService.getLatest5IncomesForCurrentUser();
        List<ExpenseDTO> latestExpense = expenseService.getLatest5ExpensesForCurrentUser();

        //using concat to add all the expense and income data in one DTO
        List<RecentTransactionDTO> recentTransactions = concat(latestIncomes.stream().map(
                income-> RecentTransactionDTO.builder()
                        .id(income.getId())
                        .profileId(profile.getId())
                        .name(income.getName())
                        .icon(income.getIcon())
                        .amount(income.getAmount())
                        .date(income.getDate())
                        .createdAt(income.getCreatedAt())
                        .updatedAt(income.getUpdatedAt())
                        .type("income")
                        .build()),
                latestExpense.stream().map(
                        expense-> RecentTransactionDTO.builder()
                        .id(expense.getId())
                        .profileId(profile.getId())
                        .name(expense.getName())
                        .icon(expense.getIcon())
                        .amount(expense.getAmount())
                        .date(expense.getDate())
                        .createdAt(expense.getCreatedAt())
                        .updatedAt(expense.getUpdatedAt())
                        .type("expense")
                        .build()))
       // as the list will be in random order cause the way they entered so we got to sort it to show
        // we will take two objects and compare it side by side using date and if date has a tiebreaker
        // compare it using createdAt
                .sorted((a, b)->{
                    int comparator = b.getDate().compareTo(a.getDate());
                    if(comparator == 0 && a.getCreatedAt() != null && b.getCreatedAt() != null){
                        return b.getCreatedAt().compareTo(a.getCreatedAt());
                    }
                    return comparator;
                }) .toList();

            /* an efficiency increase is some service calls are getting called twice so save the value in variable
               earlier-> returnValue.put("totalBalance",
               incomeService.getTotalIncomeForCurrentUser()
                        .subtract(expenseService.getTotalExpenseForCurrentUser()));
               returnValue.put("totalIncome", incomeService.getTotalIncomeForCurrentUser());
               returnValue.put("totalExpense", expenseService.getTotalExpenseForCurrentUser());
               to reduce DB call */
        BigDecimal totalIncome = incomeService.getTotalIncomeForCurrentUser();
        BigDecimal totalExpense = expenseService.getTotalExpenseForCurrentUser();
            returnValue.put("totalBalance", totalIncome.subtract(totalExpense));
            returnValue.put("totalIncome", totalIncome);
            returnValue.put("totalExpense",totalExpense);
            returnValue.put("recent5Expenses", latestExpense);
            returnValue.put("recent5Incomes", latestIncomes);
            returnValue.put("recentTransactions", recentTransactions);

            return returnValue;
    }
}
