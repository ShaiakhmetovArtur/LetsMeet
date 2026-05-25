package com.example.letsmeet;

import java.util.ArrayList;

public class Meet {
    private String id;
    private String name;
    private String address;
    private String date;
    private String time;
    private String description;
    private String lat;
    private String lon;
    private String creatorNickname;
    private int creatorAvatar;
    private ArrayList<String> players;

    public Meet(String id, String name, String address, String date, String time, String description, String lat, String lon, String creatorNickname, int creatorAvatar, ArrayList<String> players) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.date = date;
        this.time = time;
        this.description = description;
        this.lat = lat;
        this.lon = lon;
        this.creatorNickname = creatorNickname;
        this.creatorAvatar = creatorAvatar;
        this.players = players;
    }


    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ArrayList<String> getPlayers() { return players; }
    public void setPlayers(ArrayList<String> players) { this.players = players; }

    public String getLat() {
        return lat;
    }

    public String getLon() {
        return lon;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public void setLon(String lon) {
        this.lon = lon;
    }

    public String getCreatorNickname() {
        return creatorNickname;
    }

    public int getCreatorAvatar() {
        return creatorAvatar;
    }
}

