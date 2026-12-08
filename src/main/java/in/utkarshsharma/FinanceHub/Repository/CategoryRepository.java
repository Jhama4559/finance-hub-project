package in.utkarshsharma.FinanceHub.Repository;

import in.utkarshsharma.FinanceHub.Entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    // we will find categories using profile ID
    // SQL -> select * from tbl_categories where profile_id = ? 1,2,..
    List<CategoryEntity> findByProfileId(Long profileId);

    //To find one specific category we need categoryID and profileId of the user hence optional
    // SQL-> select * from tbl_categories where id = ?1 and profile_id = ?2
    Optional<CategoryEntity> findByIdAndProfileId(Long id, Long profileId);

    // select * from tbl_categories where type = ?! and profile_id = ?2
    // eg;- lets say user wants to list all the expenses
    List<CategoryEntity> findByTypeAndProfileId(String type, Long profileId);

    /* one user who's logged in cant create multiple same name categories bills, bills, bills..
    to handle this we will fetch the user using profile_id and then check what categories he has by name
    if he has same name existing we won't allow that*/
    Boolean existsByNameAndProfileId(String name, Long profileId);

}
