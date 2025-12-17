package com.example.tourplaceapp.api.models;

import com.google.gson.annotations.SerializedName;

public class ApiResponse<T> {
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("payload")
    private T payload;
    
    @SerializedName("timestamp")
    private String timestamp;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getStatus() {
        return status;
    }

    public T getPayload() {
        return payload;
    }

    public String getTimestamp() {
        return timestamp;
    }
}

