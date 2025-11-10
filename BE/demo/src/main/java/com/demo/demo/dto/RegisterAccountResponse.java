package com.demo.demo.dto;

import com.demo.demo.enums.Gender;
import com.demo.demo.enums.Role;
import lombok.Data;

@Data // Hoặc dùng @Getter @Setter nếu bạn không muốn dùng @Data
public class RegisterAccountResponse {

    private long id;
    private String email;
    private String phone;
    private String fullName;
    private Gender gender;
    private Role role;
    private String message; // Thêm một trường message để thông báo thành công

}
