package org.yearup.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories()
    {
        // get all categories
        return categoryRepository.findAll();
    }

    public Category getById(int categoryId)
    {
        // get category by id
        return categoryRepository.findById(categoryId).orElse(null);
    }

    public Category create(Category category)
    {
        // create a new category
        return categoryRepository.save(category);
    }

    public Category update(int categoryId, Category category)
    {
        // update category and return the updated category
        Category oldCategory = this.categoryRepository.findById(categoryId).orElse(null);

        //Checks if id exists, if not, bail out returning NOT_FOUND (404)
        if(oldCategory == null){
            System.out.print("Exception:");
            throw new EntityNotFoundException();
        }

        oldCategory.setName(category.getName());
        oldCategory.setDescription(category.getDescription());

        return this.categoryRepository.save(oldCategory);
    }

    public void delete(int categoryId)
    {
        // delete category
        Category category = this.categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + categoryId));

        if (category == null){
            throw new EntityNotFoundException();
        }

        this.categoryRepository.deleteById(categoryId);
    }

    public boolean existByCategory(String name) {
        return this.categoryRepository.existsByName(name);
    }
}
