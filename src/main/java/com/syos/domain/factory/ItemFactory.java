package com.syos.domain.factory;

import com.syos.domain.model.Item;
import com.syos.domain.model.ItemCode;
import com.syos.domain.model.Money;

public class ItemFactory {
    public static Item create(ItemCode code, String name, double unitPrice) {
        return new Item(code, name, Money.of(unitPrice));
    }

    public static Item create(ItemCode code, String name, Money unitPrice) {
        return new Item(code, name, unitPrice);
    }
}
