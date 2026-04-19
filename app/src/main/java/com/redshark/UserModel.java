package com.redshark;

import java.util.List;

public class UserModel {

    String name;
    String email;
    String phoneNumber;
    String imageUrl;
    String userID;
    String age;
    String gender;
    int CompletedMinutes;


    private List<String> Likes;

    UserModel(){

    }

    public UserModel(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }


    public int getCompletedMinutes() {
        return CompletedMinutes;
    }

    public void setCompletedMinutes(int completedMinutes) {
        CompletedMinutes = completedMinutes;
    }

    public List<String> getLikes() {
        return Likes;
    }

    public void setLikes(List<String> likes) {
        Likes = likes;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getUserID() {
        return userID;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
