package com.redshark;

import android.graphics.drawable.Drawable;

import java.io.Serializable;
import java.util.List;

public class HomeModel implements Serializable {

    String imageUrl;
    String date;
    String UserID;
    String title;
    String distance;
    String time;
    boolean waterBikeEnjoy;
    boolean waterBikeFitness;
    String timeStamp;
    long RemaintimeStamp;
    String gender;
    String age;
    String Location;
    double latitude;
    double longitude;
    private List<String> Likes;
    private List<String> Joined;

    HomeModel(){

    }

    public List<String> getJoined() {
        return Joined;
    }

    public void setJoined(List<String> joined) {
        Joined = joined;
    }

    public HomeModel(String imageUrl, String date, String userID, String title, String distance) {
        this.imageUrl = imageUrl;
        this.date = date;
        UserID = userID;
        this.title = title;
        this.distance = distance;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getLocation() {
        return Location;
    }

    public void setLocation(String location) {
        Location = location;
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

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public long getRemaintimeStamp() {
        return RemaintimeStamp;
    }

    public void setRemaintimeStamp(long remaintimeStamp) {
        RemaintimeStamp = remaintimeStamp;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }

    public boolean isWaterBikeFitness() {
        return waterBikeFitness;
    }

    public void setWaterBikeFitness(boolean waterBikeFitness) {
        this.waterBikeFitness = waterBikeFitness;
    }

    public boolean isWaterBikeEnjoy() {
        return waterBikeEnjoy;
    }

    public void setWaterBikeEnjoy(boolean waterBikeEnjoy) {
        this.waterBikeEnjoy = waterBikeEnjoy;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getUserID() {
        return UserID;
    }

    public void setUserID(String userID) {
        UserID = userID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }
}
