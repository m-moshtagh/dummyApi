package com.dogigiri.dummyapi.client.dto;

import java.util.List;

public class CreateItemRequest {
    private String name;
    private String description;
    private Integer quantity;
    private List<String> tags;

    public CreateItemRequest() {
    }

    public CreateItemRequest(String name, String description, Integer quantity, List<String> tags) {
        this.name = name;
        this.description = description;
        this.quantity = quantity;
        this.tags = tags;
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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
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
        sb.middleEncryptedAppend("name", name);
        sb.semiEncryptedAppend("description", description);
        sb.append("quantity", quantity);
        sb.append("tags", tags);
        return sb.toString();
    }
}
