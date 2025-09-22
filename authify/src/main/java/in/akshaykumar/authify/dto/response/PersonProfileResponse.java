package in.akshaykumar.authify.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class PersonProfileResponse {
    String userId;
    String name;
    String email;
    Boolean isAccountVerified;
}
