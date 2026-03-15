package com.graduation.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 批量新增学生响应。
 */
public class BatchCreateResponse {

    private int successCount;
    private int failCount;
    private List<ErrorItem> errors = new ArrayList<>();

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public void setFailCount(int failCount) {
        this.failCount = failCount;
    }

    public List<ErrorItem> getErrors() {
        return errors;
    }

    public void setErrors(List<ErrorItem> errors) {
        this.errors = errors != null ? errors : new ArrayList<>();
    }

    public static class ErrorItem {
        private String username;
        private String message;

        public ErrorItem() {
        }

        public ErrorItem(String username, String message) {
            this.username = username;
            this.message = message;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
