package com.example.ecommerce.service;

import com.example.ecommerce.dto.ItemDto;
import com.example.ecommerce.entity.Category;
import com.example.ecommerce.entity.Item;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.ItemRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.util.*;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ItemService {
    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public Item create(ItemDto dto){
        Item it = Item.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .stock(dto.getStock() == null ? 0 : dto.getStock())
                .build();
        if(dto.getCategoryIds() != null){
            Set<Category> cats = new HashSet<>(categoryRepository.findAllById(dto.getCategoryIds()));
            it.setCategories(cats);
        }
        return itemRepository.save(it);
    }

    @Transactional(readOnly = true)
    public Item get(Long id){
        return itemRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Item not found"));
    }

    @Transactional
    public Item update(Long id, ItemDto dto){
        Item it = get(id);
        it.setName(dto.getName());
        it.setDescription(dto.getDescription());
        it.setPrice(dto.getPrice());
        if(dto.getCategoryIds() != null){
            it.setCategories(new HashSet<>(categoryRepository.findAllById(dto.getCategoryIds())));
        }
        if(dto.getStock() != null) it.setStock(dto.getStock());
        return itemRepository.save(it);
    }

    @Transactional
    public void delete(Long id){
        itemRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<Item> search(String name, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable){
        Specification<Item> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if(name != null){
                p.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }
            if(minPrice != null){
                p.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if(maxPrice != null){
                p.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
        return itemRepository.findAll(spec, pageable);
    }
}
