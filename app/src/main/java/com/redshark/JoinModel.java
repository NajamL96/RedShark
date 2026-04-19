package com.redshark;

public class JoinModel {
    String ClassID;
    String UserID;


    JoinModel(){

    }

    public JoinModel(String classID, String userID) {
        ClassID = classID;
        UserID = userID;
    }

    public String getClassID() {
        return ClassID;
    }

    public void setClassID(String classID) {
        ClassID = classID;
    }

    public String getUserID() {
        return UserID;
    }

    public void setUserID(String userID) {
        UserID = userID;
    }
}
