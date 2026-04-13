package com.ss7_ex4.controller;

import com.ss7_ex4.model.Food;
import com.ss7_ex4.repository.FoodRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Controller
@RequestMapping("/foods")
public class FoodController {

    private static final Path STORAGE_DIR = Paths.get("C:/RikkeiFood_Temp/");

    private final FoodRepository foodRepository;

    public FoodController(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    @GetMapping
    public String showForm() {
        return "food-form";
    }

    @PostMapping("/save")
    public String saveFood(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("price") double price,
            @RequestParam("image") MultipartFile image,
            RedirectAttributes redirectAttributes
    ) throws IOException {
        if (image.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui long chon file anh.");
            return "redirect:/foods";
        }

        Files.createDirectories(STORAGE_DIR);

        String originalFileName = Path.of(image.getOriginalFilename() == null ? "image" : image.getOriginalFilename())
                .getFileName()
                .toString()
                .replaceAll("\\s+", "_");
        String storedFileName = System.currentTimeMillis() + "_" + originalFileName;
        Path targetPath = STORAGE_DIR.resolve(storedFileName);

        Files.copy(image.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        Food food = new Food();
        food.setName(name);
        food.setDescription(description);
        food.setPrice(price);
        food.setOriginalFileName(originalFileName);
        food.setStoredFileName(storedFileName);
        food.setPhysicalPath(targetPath.toString());

        Food savedFood = foodRepository.save(food);
        redirectAttributes.addFlashAttribute("successMessage", "Them mon an thanh cong.");
        return "redirect:/foods/detail?id=" + savedFood.getId();
    }

    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Food food = foodRepository.findById(id);
        if (food == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Khong tim thay mon an.");
            return "redirect:/foods";
        }

        model.addAttribute("food", food);
        return "food-detail";
    }
}
