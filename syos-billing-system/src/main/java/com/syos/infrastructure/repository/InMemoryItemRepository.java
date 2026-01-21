package com.syos.infrastructure.repository;

import com.syos.domain.model.Item;
import com.syos.domain.model.ItemCode;
import com.syos.domain.repository.ItemRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryItemRepository implements ItemRepository {
    private final Map<ItemCode, Item> items = new ConcurrentHashMap<>();

    @Override
    public void save(Item item) {
        if (item == null) throw new IllegalArgumentException("Item cannot be null");
        items.put(item.getCode(), item);
    }

    @Override
    public Optional<Item> findByCode(ItemCode code) {
        if (code == null) throw new IllegalArgumentException("Item code cannot be null");
        return Optional.ofNullable(items.get(code));
    }

    @Override
    public List<Item> findAll() {
        return new ArrayList<>(items.values());
    }

    @Override
    public boolean exists(ItemCode code) {
        if (code == null) throw new IllegalArgumentException("Item code cannot be null");
        return items.containsKey(code);
    }
}
