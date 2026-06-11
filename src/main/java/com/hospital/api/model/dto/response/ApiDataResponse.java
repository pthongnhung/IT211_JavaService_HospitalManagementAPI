package com.hospital.api.model.dto.response;

public class ApiDataResponse<T> {
    private boolean success;
    private String message;
    private T data;

    public ApiDataResponse() {}
    public ApiDataResponse(boolean success, String message, T data) { this.success = success; this.message = message; this.data = data; }
    public static <T> ApiDataResponse<T> ok(String message, T data) { return new ApiDataResponse<>(true, message, data); }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
