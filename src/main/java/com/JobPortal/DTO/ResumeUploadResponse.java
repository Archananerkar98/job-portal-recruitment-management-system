
package com.JobPortal.DTO;

public class ResumeUploadResponse {

    private String message;
    private String fileName;

    public ResumeUploadResponse() {
    }

    public ResumeUploadResponse(String message, String fileName) {
        this.message = message;
        this.fileName = fileName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
