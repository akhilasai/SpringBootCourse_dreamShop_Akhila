package com.dailycodework.dream_shops.service.product;

import com.dailycodework.dream_shops.Repository.CategoryRepository;
import com.dailycodework.dream_shops.Repository.ProductRepository;
import com.dailycodework.dream_shops.exceptions.ProductNotFoundException;
import com.dailycodework.dream_shops.model.Category;
import com.dailycodework.dream_shops.model.Product;
import com.dailycodework.dream_shops.request.AddProductRequest;
import com.dailycodework.dream_shops.request.ProductUpdateRequest;

import java.util.List;
import java.util.Optional;

public class productService implements IProductService{
    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    @Override
    public Product addProduct(AddProductRequest request) {
        //check if the category is found in DB
        //if yes, set it as the new product category
        //if no, the save it as a new category
        //the set as the new product category
        Category category = Optional.ofNullable(categoryRepository.findByName(request.getCategory().getName()))
                .orElseGet(()->{
                    Category newCategory = new Category();
                    newCategory.setName(request.getCategory().getName());
                    return categoryRepository.save(newCategory);
                });
        request.setCategory(category);

        return productRepository.save(createProduct(request,category));
    }

    private Product createProduct(AddProductRequest request, Category category){
        return new Product(
                request.getName(),
                request.getBrand(),
                request.getDescription(),
                request.getPrice(),
                request.getInventory(),
                category
        );
    }
    @Override
    public void deleteProductById(Long id) {
        productRepository.findById(id).
                ifPresentOrElse(productRepository::delete,()->{
                    throw new ProductNotFoundException("Product Not Found");
                });
    }

    @Override
    public Product updateProduct(ProductUpdateRequest request,Long id) {
        return productRepository.findById(id)
                .map(existingProduct->updateExistingProduct(existingProduct,request))
                .map(productRepository::save)
                .orElseThrow(()->new ProductNotFoundException("Product Not " +
                        "found"));
    }

    private Product updateExistingProduct(Product existingProduct,ProductUpdateRequest request){
        existingProduct.setName(request.getName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setInventory(request.getInventory());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setBrand(request.getBrand());

        Category category = categoryRepository.findByName(request.getName());
        existingProduct.setCategory(category);

        return existingProduct;
    }
    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id).
                orElseThrow(()->new ProductNotFoundException("Product not found"));
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> getProductsByCategory(String Category) {
        return productRepository.findByCategoryName(Category);
    }

    @Override
    public List<Product> getProductsByBrand(String brand) {
        return productRepository.findByBrand(brand);
    }

    @Override
    public List<Product> getProductsByCategoryAndBrand(String category, String brand) {
        return productRepository.findByCategoryNameAndBrand(category,brand);
    }

    @Override
    public List<Product> getProductsByName(String name) {
        return productRepository.findByName(name);
    }

    @Override
    public List<Product> getProductsByBrandAndName(String brand, String name) {
        return productRepository.findByBrandAndName(brand,name);
    }

    @Override
    public Long countProductsByBrandAndName(String brand, String name) {
        return productRepository.countByBrandAndName(brand,name);
    }
}
