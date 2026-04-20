package com.example.javawebhackathon.controller;

import com.example.javawebhackathon.model.Attraction;
import com.example.javawebhackathon.service.AttractionService;
import com.example.javawebhackathon.validation.AttractionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@Controller
public class AttractionController {

    @Autowired
    private AttractionService service;

    @Autowired
    private AttractionValidator validator;

    @GetMapping("/")
    public String home() {
        return "redirect:/attractions";
    }

    @GetMapping("/attractions")
    public String list(Model model, @RequestParam(name = "keyword", required = false) String keyword) {
        model.addAttribute("attractions", service.search(keyword));
        return "attraction-list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("attraction", new Attraction());
        return "attraction-form";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute("attraction") Attraction attraction,
                      BindingResult result,
                      @RequestParam(value = "file", required = false) MultipartFile file) {
        validator.validate(attraction, result);

        if (result.hasErrors()) {
            return "attraction-form";
        }

        if (!saveUploadedFile(attraction, file, result)) {
            return "attraction-form";
        }

        service.save(attraction);
        return "redirect:/attractions";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("attraction", service.findById(id));
        return "attraction-form";
    }

    @PostMapping({"/edit", "/edit/{id}"})
    public String edit(@ModelAttribute("attraction") Attraction attraction,
                       BindingResult result,
                       @PathVariable(name = "id", required = false) Long id,
                       @RequestParam(value = "file", required = false) MultipartFile file) throws Exception {
        if (attraction.getId() == null && id != null) {
            attraction.setId(id);
        }

        Attraction existingAttraction = service.findById(attraction.getId());
        if (existingAttraction == null) {
            result.addError(new FieldError("attraction", "id", "Ban ghi khong ton tai"));
            return "attraction-form";
        }

        validator.validate(attraction, result);

        if (result.hasErrors()) {
            return "attraction-form";
        }

        if (!saveUploadedFile(attraction, file, result)) {
            return "attraction-form";
        }

        if (file == null || file.isEmpty()) {
            attraction.setCoverImage(existingAttraction.getCoverImage());
        }

        service.save(attraction);
        return "redirect:/attractions";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id) {
        service.delete(id);
        return "redirect:/attractions";
    }

    private boolean saveUploadedFile(Attraction attraction, MultipartFile file, BindingResult result) {
        if (file == null || file.isEmpty()) {
            return true;
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isBlank()) {
            result.rejectValue("coverImage", "err", "File khong hop le");
            return false;
        }

        File uploadDir = new File("uploads");
        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            result.rejectValue("coverImage", "err", "Khong tao duoc thu muc uploads");
            return false;
        }

        try {
            file.transferTo(new File(uploadDir, fileName));
            attraction.setCoverImage(fileName);
            return true;
        } catch (IOException ex) {
            result.rejectValue("coverImage", "err", "Khong luu duoc file");
            return false;
        }
    }
}
