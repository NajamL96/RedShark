package com.redshark;

public class RecordedClassModel {
    String imageUrl;
    String date;
    String UserID;
    String title;
    String distance;
    String time;
    boolean waterBikeEnjoy;
    boolean waterBikeFitness;
    long RemaintimeStamp;

    RecordedClassModel(){

    }

    public RecordedClassModel(String imageUrl, String date, String userID, String title, String distance, String time, boolean waterBikeEnjoy, boolean waterBikeFitness) {
        this.imageUrl = imageUrl;
        this.date = date;
        UserID = userID;
        this.title = title;
        this.distance = distance;
        this.time = time;
        this.waterBikeEnjoy = waterBikeEnjoy;
        this.waterBikeFitness = waterBikeFitness;
    }


    public long getRemaintimeStamp() {
        return RemaintimeStamp;
    }

    public void setRemaintimeStamp(long remaintimeStamp) {
        RemaintimeStamp = remaintimeStamp;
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

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public boolean isWaterBikeEnjoy() {
        return waterBikeEnjoy;
    }

    public void setWaterBikeEnjoy(boolean waterBikeEnjoy) {
        this.waterBikeEnjoy = waterBikeEnjoy;
    }

    public boolean isWaterBikeFitness() {
        return waterBikeFitness;
    }

    public void setWaterBikeFitness(boolean waterBikeFitness) {
        this.waterBikeFitness = waterBikeFitness;
    }
}
