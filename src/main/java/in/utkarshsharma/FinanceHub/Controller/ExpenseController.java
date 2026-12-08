package in.utkarshsharma.FinanceHub.Controller;

import in.utkarshsharma.FinanceHub.DTO.ExpenseDTO;
import in.utkarshsharma.FinanceHub.Service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;

    @PostMapping("/addexpense")
    public ResponseEntity<ExpenseDTO> addExpense(@RequestBody ExpenseDTO expenseDTO){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.addExpense(expenseDTO));
    }

    @GetMapping("/currentmonthexpenses")
    public ResponseEntity<List<ExpenseDTO>> getCurrentMonthExpenses(){
        return ResponseEntity.ok(expenseService.getCurrentMonthExpensesForCurrentUser());
    }
    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long expenseId){
        expenseService.deleteExpense(expenseId);
        return ResponseEntity.noContent().build();
    }

}
