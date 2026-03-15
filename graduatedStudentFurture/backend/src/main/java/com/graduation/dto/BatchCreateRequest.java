package com.graduation.dto;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 批量新增学生请求。items 中未填 password 时使用 defaultPassword。
 */
public class BatchCreateRequest {

    @Size(max = 32)
    private String defaultPassword = "123456";  // 可选，未填或不足6位时后端使用默认 123456

    @NotEmpty(message = "批量列表不能为空")
    @Valid
    private List<BatchStudentItem> items;

    public String getDefaultPassword() {
        return defaultPassword;
    }

    public void setDefaultPassword(String defaultPassword) {
        this.defaultPassword = defaultPassword;
    }

    public List<BatchStudentItem> getItems() {
        return items;
    }

    public void setItems(List<BatchStudentItem> items) {
        this.items = items;
    }

    public static class BatchStudentItem {
        @javax.validation.constraints.NotBlank(message = "账号不能为空")
        @Size(max = 64)
        private String username;

        @Size(min = 6, max = 32, message = "密码至少6位")
        private String password;  // 可选，不填则用 defaultPassword

        @Size(max = 64)
        private String realName;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getRealName() {
            return realName;
        }

        public void setRealName(String realName) {
            this.realName = realName;
        }
    }
}
