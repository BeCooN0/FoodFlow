package com.example.foodflow.service;

import com.example.foodflow.dto.DishRequestDto;
import com.example.foodflow.dto.DishResponseDto;
import com.example.foodflow.entity.Dish;
import com.example.foodflow.entity.Restaurant;
import com.example.foodflow.entity.enums.DishStatus;
import com.example.foodflow.repository.DishRepository;
import com.example.foodflow.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DishService {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;

    public DishResponseDto addDish(DishRequestDto dto) {

        Restaurant restaurant = restaurantRepository.findById(dto.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("რესტორანი ვერ მოიძებნა ID-ით: " + dto.getRestaurantId()));

        Dish dish = new Dish();
        dish.setName(dto.getName());
        dish.setDescription(dto.getDescription());
        dish.setPrice(dto.getPrice());

        dish.setStatus(DishStatus.AVAILABLE);
        dish.setRestaurantId(restaurant.getId());

        Dish savedDish = dishRepository.save(dish);

        log.info("რესტორნისთვის (ID: {}) წარმატებით დაემატა ახალი კერძი: {}", restaurant.getId(), savedDish.getName());

        DishResponseDto responseDto = new DishResponseDto();
        responseDto.setId(savedDish.getId());
        responseDto.setName(savedDish.getName());
        responseDto.setDescription(savedDish.getDescription());
        responseDto.setPrice(savedDish.getPrice());
        responseDto.setStatus(savedDish.getStatus());
        responseDto.setRestaurantId(savedDish.getRestaurantId());

        return responseDto;
    }
}