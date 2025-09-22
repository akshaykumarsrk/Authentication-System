package in.akshaykumar.authify.dto.request;

import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PersonProfileRequest
{

    // these are the validations that must be fulfill while enterting your details
    // we should write @Valid in controller class while accepting parameters
    // to validate the Bean

    @NotBlank(message = "Name should not be empty")
    String name;

    @Email(message = "Enter valid email address")
    @NotNull(message = "Email should not be empty")
    String email;

    @Size(min = 6, message = "Password must be atleast 6 characters")  // minimum digit is 6 for thr password
    String password;
}
