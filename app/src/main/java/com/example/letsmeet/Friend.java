package com.example.letsmeet;

public class Friend {
    private String name;
    private String phone;
    private int avatarColor;

    @Override
    public String toString() {
        return "Friend{" +
                "name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", avatarColor=" + avatarColor +
                '}';
    }

    public Friend(String name, String phone, int avatarColor) {
        this.name = name;
        this.phone = phone;
        this.avatarColor = avatarColor;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public int getAvatarColor() {
        return avatarColor;
    }
}
