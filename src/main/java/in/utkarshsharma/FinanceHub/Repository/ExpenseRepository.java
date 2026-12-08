package in.utkarshsharma.FinanceHub.Repository;

import in.utkarshsharma.FinanceHub.Entity.ExpenseEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long> {

    // for List of expenses of the current user
    // select * from tbl_expenses where profile_id = ? order by date desc
    List<ExpenseEntity> findByProfileIdOrderByDateDesc(Long profileId);

    // top 5 expenses for the current user
    // select * from tbl_expenses where profile_id = ? order by date desc limit 5
    List<ExpenseEntity>findTop5ByProfileIdOrderByDateDesc(Long profileId);

    // rather than using complex finder methods we can use JPQL
    // e.profile.id means "for this expense, go to its profile, and take that profile's id"
    @Query("SELECT SUM(e.amount) FROM ExpenseEntity e WHERE e.profile.id = :profileId")
    BigDecimal findTotalExpenseByProfileId(@Param("profileId") Long profileId);

    // using profileId finds LIKE %milk% between 2 selected dates
    // sort is recognized by Spring and adds ORDER BY
    // select * from tbl_expenses where profile_id = ? AND date BETWEEN '' AND ''
    // AND LOWER(name) LIKE %milk% ORDER BY whatever
    List<ExpenseEntity> findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
            Long profileId,
            LocalDate startDate,
            LocalDate endDate,
            String keyword,
            Sort sort
    );

    // in expense and income dashboard it will be displaying the current month entries
    List<ExpenseEntity>findByProfileIdAndDateBetween(Long profileId, LocalDate startDate, LocalDate endDate);

    // used in delete find the profile by pId and expenseId
    Optional<ExpenseEntity> findByIdAndProfileId(Long id, Long profileId);

    // to handle delete category if any expense exists under a category it will return true, and it won't be deleted
    // SQL-> SELECT EXISTS ( SELECT 1  FROM tbl_expenses WHERE category_id = ?) ;
    boolean existsByCategoryId(Long categoryId);

    // for every user fetching the expenses each user in each day to show it in email
    List<ExpenseEntity> findByProfileIdAndDate(Long profileId, LocalDate date);
}
