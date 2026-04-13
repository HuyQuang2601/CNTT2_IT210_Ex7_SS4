package com.ss7_ex4.repository;

import com.ss7_ex4.model.Food;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class FoodRepository {

    private final AtomicLong idGenerator = new AtomicLong(0);
    private final Map<Long, Food> foods = new ConcurrentHashMap<>();

    public Food save(Food food) {
        long id = idGenerator.incrementAndGet();
        food.setId(id);
        foods.put(id, food);
        return food;
    }

    public Food findById(Long id) {
        return foods.get(id);
    }
}
