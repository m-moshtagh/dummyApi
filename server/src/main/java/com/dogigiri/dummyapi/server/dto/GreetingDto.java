package com.dogigiri.dummyapi.server.dto;

public class GreetingDto {
    private String name;
    private String greeting;

    public GreetingDto() {
    }

    public GreetingDto(String name, String greeting) {
        this.name = name;
        this.greeting = greeting;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGreeting() {
        return greeting;
    }

    public void setGreeting(String greeting) {
        this.greeting = greeting;
    }

    @Override
    public String toString() {
        var sb = new com.tosan.tools.tostring.ToStringBuilderImpl(this);
        sb.middleEncryptedAppend("name", name);
        sb.leftEncryptedAppend("greeting", greeting);
        return sb.toString();
    }
}
