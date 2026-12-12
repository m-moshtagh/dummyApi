package com.dogigiri.dummyapi.client.logging;

import com.dogigiri.dummyapi.client.dto.ItemDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.lang.reflect.Type;
import java.util.List;

public final class DtoTypes {

    public static final Type ITEM_LIST = new TypeReference<List<ItemDto>>() {
    }.getType();

    private DtoTypes() {
    }
}
