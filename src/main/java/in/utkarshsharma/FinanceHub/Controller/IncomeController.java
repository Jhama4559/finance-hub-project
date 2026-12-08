package in.utkarshsharma.FinanceHub.Controller;

import in.utkarshsharma.FinanceHub.DTO.IncomeDTO;
import in.utkarshsharma.FinanceHub.Service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/incomes")

public class IncomeController {
    private final IncomeService incomeService;

    @PostMapping("/addincome")
    public ResponseEntity<IncomeDTO> addIncome(@RequestBody IncomeDTO incomeDTO){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incomeService.addIncome(incomeDTO));
    }

    @GetMapping("/currentmonthincomes")
    public ResponseEntity<List<IncomeDTO>> getCurrentMonthIncomes(){
        return ResponseEntity.ok(incomeService.getCurrentMonthIncomesForCurrentUser());
    }
    @DeleteMapping("/{incomeId}")
    public ResponseEntity<Void> deleteIncome(@PathVariable Long incomeId){
        incomeService.deleteIncome(incomeId);
        return ResponseEntity.noContent().build();
    }

}
