package com.dogigiri.dummyapi.server.dto;

import java.util.List;

public class ItemDto {
    private Long id;
    private String name;
    private String description;
    private int quantity;
    private List<String> tags;

    public ItemDto() {
    }

    public ItemDto(Long id, String name, String description, int quantity, List<String> tags) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.quantity = quantity;
        this.tags = tags;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    @Override
    public String toString() {
        var sb = new com.tosan.tools.tostring.ToStringBuilderImpl(this);
        sb.append("id", id);
        sb.middleEncryptedAppend("name", name);
        sb.semiEncryptedAppend("description", description);
        sb.append("quantity", quantity);
        sb.append("tags", tags);
        return sb.toString();
    }
}
