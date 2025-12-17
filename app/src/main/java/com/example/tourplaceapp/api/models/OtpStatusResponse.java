package com.example.tourplaceapp.api.models;

public class OtpStatusResponse {
    private Boolean hasOtp;
    private Integer remainingSeconds;
    private String message;

    public Boolean getHasOtp() {
        return hasOtp;
    }

    public void setHasOtp(Boolean hasOtp) {
        this.hasOtp = hasOtp;
    }

    public Integer getRemainingSeconds() {
        return remainingSeconds;
    }

    public void setRemainingSeconds(Integer remainingSeconds) {
        this.remainingSeconds = remainingSeconds;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    
    public boolean isHasOtp() {
        return hasOtp != null && hasOtp;
    }
}
