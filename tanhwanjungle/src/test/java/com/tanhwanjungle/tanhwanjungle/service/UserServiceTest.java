package com.tanhwanjungle.tanhwanjungle.service;

import com.tanhwanjungle.tanhwanjungle.entity.User;
import com.tanhwanjungle.tanhwanjungle.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService; // 실제 테스트 대상

    @Test
    void register_whenEmailExists_thenThrow() {
        when(userRepository.existsByEmail("a@a.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register("name", "a@a.com", "pwd"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already used");

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_whenNewEmail_thenSaveAndReturnUser() {
        when(userRepository.existsByEmail("b@b.com")).thenReturn(false);

        ArgumentCaptor<User> cap = ArgumentCaptor.forClass(User.class);
        User saved = new User("name", "b@b.com", "$2a$12$ExampleHashValueDontUse");
        // 저장 시 DB가 id를 채워서 반환한다고 가정
        // setId가 없으면 reflection error; User class에는 setId 없음 — 대신 repository 반환값을 만들어 id 포함 생성자로 대체하자
        // 하지만 현재 User 엔티티에 setId가 없으니, repository.save will return the same object with id assumed
        // to keep it simple, we return the passed User but we can assert capture values.
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            // side-effect: pretend DB assigned id via reflection isn't possible; we'll just return u
            return u;
        });

        User result = userService.register("name", "b@b.com", "secret");

        // verify repository.save called with a User whose fields are correct
        verify(userRepository).save(cap.capture());
        User passed = cap.getValue();

        assertThat(passed.getEmail()).isEqualTo("b@b.com");
        assertThat(passed.getUsername()).isEqualTo("name");

        // 비밀번호가 평문과 다르다면 해시화 되었을 가능성이 큼
        assertThat(passed.getPasswordHash()).isNotEqualTo("secret");
        assertThat(result.getEmail()).isEqualTo("b@b.com");
    }

    @Test
    void authenticate_withCorrectCredentials_returnsUser() {
        String raw = "pw123";

        // Create a BCrypt hash using Spring's encoder for compatibility
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashed = encoder.encode(raw);

        User u = new User("nm", "c@c.com", hashed);
        when(userRepository.findByEmail("c@c.com")).thenReturn(Optional.of(u));

        Optional<User> opt = userService.authenticate("c@c.com", raw);

        assertThat(opt).isPresent();
        assertThat(opt.get().getEmail()).isEqualTo("c@c.com");
    }

    @Test
    void authenticate_withWrongPassword_returnsEmpty() {
        String raw = "correctpw";
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashed = encoder.encode(raw);

        User u = new User("nm", "d@d.com", hashed);
        when(userRepository.findByEmail("d@d.com")).thenReturn(Optional.of(u));

        Optional<User> opt = userService.authenticate("d@d.com", "wrongpw");

        assertThat(opt).isEmpty();
    }
}
