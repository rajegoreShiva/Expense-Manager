package com.expensemanager.user.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import com.expensemanager.user.entity.Role;
import com.expensemanager.user.entity.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private Boolean active;
    private Role role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 
     * @param user
     * @return {@link UserDTO}
     */
    public static UserDTO mapTo(User user) {
        return new UserDTO(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(), user.getActive(),
                user.getRole(), user.getCreatedAt(), user.getUpdatedAt());

    }
}
