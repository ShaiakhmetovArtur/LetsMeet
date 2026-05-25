package com.example.letsmeet;

public class Player {
    private String name;
    private String phone;
    private int avatarColor;
    private boolean isChecked;

    @Override
    public String toString() {
        return "Friend{" +
                "name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", avatarColor='" + avatarColor + '\'' +
                ", is checked=" + isChecked +
                '}';
    }

    public Player(String name, String phone, int avatarColor) {
        this.name = name;
        this.phone = phone;
        this.avatarColor = avatarColor;
        this.isChecked = false;
    }

    public String getName() { return name; }
    public int getAvatarColor() { return avatarColor; }

    public String getPhone() { return phone; }

    public boolean isChecked() { return isChecked; }
    public void setChecked(boolean checked) { isChecked = checked; }
}