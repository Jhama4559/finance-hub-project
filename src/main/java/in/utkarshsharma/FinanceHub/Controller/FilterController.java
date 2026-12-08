package in.utkarshsharma.FinanceHub.Controller;

import in.utkarshsharma.FinanceHub.DTO.ExpenseDTO;
import in.utkarshsharma.FinanceHub.DTO.FilterDTO;
import in.utkarshsharma.FinanceHub.DTO.IncomeDTO;
import in.utkarshsharma.FinanceHub.Service.ExpenseService;
import in.utkarshsharma.FinanceHub.Service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/filter")
public class FilterController {

    private final ExpenseService expenseService;
    private final IncomeService incomeService;

    @PostMapping
    // the return type is ? cause the method can return either an IncomeDTO or an ExpenseDTO
    public ResponseEntity<?> filterTransactions(@RequestBody FilterDTO filterDTO){

        //preparing the incoming data for validation
        LocalDate startDate = filterDTO.getStartDate() != null ? filterDTO.getStartDate(): LocalDate.MIN; // recent most date
        LocalDate endDate = filterDTO.getEndDate() != null ? filterDTO.getEndDate(): LocalDate.now();
        String keyword = filterDTO.getKeyword() != null ? filterDTO.getKeyword() : "";
        String sortField = filterDTO.getSortField() != null? filterDTO.getSortField() : "date";
        Sort.Direction direction = "desc".equalsIgnoreCase(filterDTO.getSortOrder()) ? Sort.Direction.DESC : Sort.Direction.ASC;

        // passing the thing which it has to be sorted and in which direction to the Sort to make it a Sort object as the repo accepts that
        Sort sort = Sort.by(direction, sortField);
        if("income".equalsIgnoreCase(filterDTO.getType())){
            List<IncomeDTO> incomes = incomeService.filterIncomes(startDate,endDate,keyword,sort);
            return ResponseEntity.ok(incomes);
        } else if("expense".equalsIgnoreCase(filterDTO.getType())){
            List<ExpenseDTO> expenses = expenseService.filterExpenses(startDate,endDate,keyword,sort);
            return ResponseEntity.ok(expenses);
        }
        else{
            return ResponseEntity.badRequest().body("Invalid Type. Must be 'income' or 'expense'");
        }
    }
}
