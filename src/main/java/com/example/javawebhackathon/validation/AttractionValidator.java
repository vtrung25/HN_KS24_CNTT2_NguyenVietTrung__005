package com.example.javawebhackathon.validation;

import com.example.javawebhackathon.model.Attraction;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class AttractionValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return Attraction.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        Attraction attraction = (Attraction) target;

        if (attraction.getName() == null || attraction.getName().trim().isEmpty()) {
            errors.rejectValue("name", "err", "Khong duoc de trong");
        } else if (attraction.getName().length() < 10 || attraction.getName().length() > 200) {
            errors.rejectValue("name", "err", "Ten phai co tu 10 den 200 ky tu");
        }

        if (attraction.getLocation() == null || attraction.getLocation().trim().isEmpty()) {
            errors.rejectValue("location", "err", "Khong duoc de trong");
        }

        if (attraction.getRating() == null) {
            errors.rejectValue("rating", "err", "Khong duoc de trong");
        } else if (attraction.getRating() < 1.0 || attraction.getRating() > 5.0) {
            errors.rejectValue("rating", "err", "Phai co gia tri tu 1.0 den 5.0");
        }
    }
}
