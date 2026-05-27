package com.bancaffee.controller;

import com.bancaffee.model.Product;
import com.bancaffee.repository.ProductRepository;
import com.bancaffee.repository.StoreRepository;
import com.bancaffee.repository.SubCategoryRepository;
import com.bancaffee.util.VietnameseHelper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Controller
public class HomeController {
    private final ProductRepository productRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final StoreRepository storeRepository;
    public HomeController(ProductRepository productRepository, SubCategoryRepository subCategoryRepository, StoreRepository storeRepository) {
        this.productRepository = productRepository;
        this.subCategoryRepository = subCategoryRepository;
        this.storeRepository = storeRepository;
    }

    @GetMapping({"/", "/home", "/home/index"})
    public String index(@RequestParam(required = false) String maDm,
                        @RequestParam(required = false) String keyword,
                        @RequestParam(required = false) BigDecimal minPrice,
                        @RequestParam(required = false) BigDecimal maxPrice,
                        @RequestParam(required = false) String sortOrder,
                        @RequestParam(required = false) String[] selectedTypes,
                        Model model) {
        model.addAttribute("sliderProducts", productRepository.findTop3ByOrderByPriceDesc());
        List<Product> products = productRepository.findAllWithCategory().stream()
                .filter(p -> p.getSubcategoryId() == null || !p.getSubcategoryId().equals("DM00000012"))
                .toList();
        String currentFilter = "Tất cả sản phẩm";
        if (maDm != null && !maDm.isBlank()) {
            String value = maDm.trim();
            products = products.stream().filter(p -> p.getSubcategoryId() != null && p.getSubcategoryId().contains(value)).toList();
            currentFilter = subCategoryRepository.findFirstBySubCategoryIdContaining(value).map(x -> x.getSubCategoryName()).orElse(value);
        }
        if (keyword != null && !keyword.isBlank()) {
            String key = VietnameseHelper.removeSign(keyword.trim()).toLowerCase();
            products = products.stream().filter(p -> VietnameseHelper.removeSign(p.getProductName()).toLowerCase().contains(key)).toList();
            currentFilter = "Kết quả tìm kiếm: '" + keyword.trim() + "'";
        }
        if (minPrice != null) products = products.stream().filter(p -> p.getPrice().compareTo(minPrice) >= 0).toList();
        if (maxPrice != null) products = products.stream().filter(p -> p.getPrice().compareTo(maxPrice) <= 0).toList();
        if (selectedTypes != null && selectedTypes.length > 0) {
            List<String> types = Arrays.asList(selectedTypes);
            products = products.stream().filter(p -> p.getSubcategory() != null && types.stream().anyMatch(type ->
                    p.getSubcategory().getSubCategoryName().contains(type) ||
                    (p.getSubcategory().getCategory() != null && p.getSubcategory().getCategory().getCategoryName().contains(type))
            )).toList();
        }
        if ("price_asc".equals(sortOrder)) products = products.stream().sorted(Comparator.comparing(Product::getPrice)).toList();
        else if ("price_desc".equals(sortOrder)) products = products.stream().sorted(Comparator.comparing(Product::getPrice).reversed()).toList();
        else if ("popular".equals(sortOrder)) products = products.stream().sorted(Comparator.comparing((Product p) -> p.getOrderDetails() == null ? 0 : p.getOrderDetails().size()).reversed()).toList();
        else products = products.stream().sorted(Comparator.comparing(Product::getProductId).reversed()).toList();
        model.addAttribute("products", products);
        model.addAttribute("categories", subCategoryRepository.findAll(Sort.by("subCategoryName")));
        model.addAttribute("selectedTypes", selectedTypes == null ? List.of() : Arrays.asList(selectedTypes));
        model.addAttribute("currentFilter", currentFilter);
        model.addAttribute("minPrice", minPrice == null ? BigDecimal.ZERO : minPrice);
        model.addAttribute("maxPrice", maxPrice == null ? BigDecimal.valueOf(200000) : maxPrice);
        model.addAttribute("sortOrder", sortOrder);
        model.addAttribute("activeMaDm", maDm);
        model.addAttribute("keyword", keyword);
        return "home/index";
    }

    @GetMapping("/home/detail")
    public String detail(@RequestParam String id, Model model) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) return "error/404";
        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", productRepository.findTop4BySubcategory_SubCategoryIdAndProductIdNot(product.getSubcategoryId(), id));
        return "home/detail";
    }

    @GetMapping("/home/search")
    public String search(@RequestParam(required = false) String keyword, Model model) {
        return index(null, keyword, null, null, null, null, model);
    }

    @GetMapping("/home/contact")
    public String contact(Model model) { model.addAttribute("stores", storeRepository.findAll()); return "home/contact"; }
    @GetMapping("/home/about")
    public String about() { return "home/about"; }
    @GetMapping("/home/privacy")
    public String privacy() { return "home/privacy"; }
    @GetMapping("/home/menu")
    public String menu(Model model) { model.addAttribute("categories", subCategoryRepository.findAll(Sort.by("subCategoryName"))); return "home/menu"; }
}
