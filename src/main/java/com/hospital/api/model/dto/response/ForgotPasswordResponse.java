package com.hospital.api.model.dto.response;

import java.time.LocalDateTime;

public class ForgotPasswordResponse {
    private String resetToken;
    private LocalDateTime expiryDate;
    private String note;

    public ForgotPasswordResponse(String resetToken, LocalDateTime expiryDate, String note) {
        this.resetToken = resetToken;
        this.expiryDate = expiryDate;
        this.note = note;
    }

    public String getResetToken() { return resetToken; }
    public LocalDateTime getExpiryDate() { return expiryDate; }
    public String getNote() { return note; }
}
