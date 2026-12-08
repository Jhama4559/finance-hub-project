package in.utkarshsharma.FinanceHub.Service;

import in.utkarshsharma.FinanceHub.DTO.CategoryDTO;
import in.utkarshsharma.FinanceHub.Entity.CategoryEntity;
import in.utkarshsharma.FinanceHub.Entity.ProfileEntity;
import in.utkarshsharma.FinanceHub.Repository.CategoryRepository;
import in.utkarshsharma.FinanceHub.Repository.ExpenseRepository;
import in.utkarshsharma.FinanceHub.Repository.IncomeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;

    // to handle delete categories, if any income or expense is linked to any category it won't be deleted
    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;

    // save the category
    public CategoryDTO saveCategory(CategoryDTO categoryDTO){

        ProfileEntity profile = profileService.getCurrentProfile();

        // first we need to check if the category of same name exists or not
        // now this method in repo takes two fields name and profileId to get profileId we inject Profile service
        if(categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), profile.getId())){
            throw new RuntimeException("Category of this name already exists");
        }

        // if not present then we got to save the category to save we need entity hence the helper method
        CategoryEntity newCategory = toEntity(categoryDTO, profile);
        categoryRepository.save(newCategory);
        return toDTO(newCategory);
    }

    //get list of categories for current profile
    public List<CategoryDTO> getCategoriesForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentProfile();
        List<CategoryEntity> categories = categoryRepository.findByProfileId(profile.getId());
        return categories.stream()
                .map(this::toDTO)
                .toList();
    }

    // get list of categories by type expense, income
    public List<CategoryDTO> getCategoriesByTypeForCurrentUser(String type){
        ProfileEntity profile = profileService.getCurrentProfile();
        List<CategoryEntity> categoriesByType = categoryRepository.findByTypeAndProfileId(type, profile.getId());
        return categoriesByType.stream().map(this::toDTO).toList();
    }

    // update existing category find using category id and profile id to load the item and then update
    public CategoryDTO updateCategory(Long categoryId, CategoryDTO categoryDTO){
        ProfileEntity profile = profileService.getCurrentProfile();
        CategoryEntity existingCategory = categoryRepository.findByIdAndProfileId(categoryId, profile.getId())
                .orElseThrow(()-> new RuntimeException("Category not found"));
        existingCategory.setName(categoryDTO.getName());
        existingCategory.setIcon(categoryDTO.getIcon());
        existingCategory = categoryRepository.save(existingCategory);
        return toDTO(existingCategory);
    }

    // handling delete category
    public void deleteCategory(Long categoryId){
        ProfileEntity profile = profileService.getCurrentProfile();
        CategoryEntity entity = categoryRepository.findByIdAndProfileId(categoryId, profile.getId())
                .orElseThrow(()->new RuntimeException("Category Not Found"));

        // if to a category any (expense/income) exists under it block the delete if not delete it
        if(expenseRepository.existsByCategoryId(categoryId)
           || incomeRepository.existsByCategoryId(categoryId)){
            throw new RuntimeException("Category is in use. Move or delete it's records");
        }
        categoryRepository.delete(entity);
    }


    //helper method DTO->ENTITY->DTO
    private CategoryEntity toEntity(CategoryDTO categoryDTO, ProfileEntity profile){
        return CategoryEntity.builder()
                .name(categoryDTO.getName())
                .icon(categoryDTO.getIcon())
                .profile(profile) // saving the profile entity object profile in the profile field
                .type(categoryDTO.getType())
                .build();
    }

    private CategoryDTO toDTO(CategoryEntity entity){
        return CategoryDTO.builder()
                .id(entity.getId())

                // one line if else condition ? valueIfTrue : valueIfFalse
                .profileId(entity.getProfile() != null ? entity.getProfile().getId(): null)
                .name(entity.getName())
                .icon(entity.getIcon())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .type(entity.getType())
                .build();
    }
}
