package com.kdongd.witudy.service;

import com.kdongd.witudy.domain.Member;
import com.kdongd.witudy.dto.request.LoginRequest;
import com.kdongd.witudy.dto.request.ReissueRequest;
import com.kdongd.witudy.dto.request.SignupRequest;
import com.kdongd.witudy.dto.response.MemberResponse;
import com.kdongd.witudy.dto.response.TokenResponse;
import com.kdongd.witudy.exception.BusinessException;
import com.kdongd.witudy.exception.ErrorCode;
import com.kdongd.witudy.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// 테스트용 H2(src/test/resources/application.yml)에서 실행된다.
// 테스트끼리 같은 DB를 쓰므로 이메일·닉네임을 매번 새로 만들어 충돌을 피한다.
@SpringBootTest
class AuthServiceTest {

    private static final String PASSWORD = "password123";

    @Autowired
    private AuthService authService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("회원가입하면 비밀번호는 암호화되어 저장되고 빈 프로필이 함께 생성된다")
    void signup() {
        SignupRequest request = signupRequest();

        MemberResponse response = authService.signup(request);

        Member saved = memberRepository.findByEmail(request.email()).orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, saved.getPassword())).isTrue();
        assertThat(response.nickname()).isEqualTo(request.nickname());
        assertThat(response.introduction()).isNull();
    }

    @Test
    @DisplayName("이미 가입된 이메일로 가입하면 DUPLICATE_EMAIL 예외가 발생한다")
    void signupDuplicateEmail() {
        SignupRequest first = signupRequest();
        authService.signup(first);

        SignupRequest sameEmail = new SignupRequest(first.email(), PASSWORD, uniqueNickname());

        assertThatThrownBy(() -> authService.signup(sameEmail))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.DUPLICATE_EMAIL));
    }

    @Test
    @DisplayName("비밀번호가 틀리면 INVALID_LOGIN 예외가 발생한다")
    void loginWrongPassword() {
        SignupRequest request = signupRequest();
        authService.signup(request);

        assertThatThrownBy(() -> authService.login(new LoginRequest(request.email(), "wrongpassword")))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.INVALID_LOGIN));
    }

    @Test
    @DisplayName("재발급하면 리프레시 토큰이 교체되어, 이전 리프레시 토큰은 다시 쓸 수 없다")
    void reissueRotatesRefreshToken() {
        TokenResponse loginTokens = signupAndLogin();

        TokenResponse reissued = authService.reissue(new ReissueRequest(loginTokens.refreshToken()));

        assertThat(reissued.refreshToken()).isNotEqualTo(loginTokens.refreshToken());
        assertThatThrownBy(() -> authService.reissue(new ReissueRequest(loginTokens.refreshToken())))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN));
    }

    @Test
    @DisplayName("로그아웃하면 리프레시 토큰이 삭제되어 재발급할 수 없다")
    void logoutDeletesRefreshToken() {
        SignupRequest request = signupRequest();
        MemberResponse member = authService.signup(request);
        TokenResponse tokens = authService.login(new LoginRequest(request.email(), PASSWORD));

        authService.logout(member.id());

        assertThatThrownBy(() -> authService.reissue(new ReissueRequest(tokens.refreshToken())))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN));
    }

    private TokenResponse signupAndLogin() {
        SignupRequest request = signupRequest();
        authService.signup(request);
        return authService.login(new LoginRequest(request.email(), PASSWORD));
    }

    private SignupRequest signupRequest() {
        return new SignupRequest(UUID.randomUUID() + "@witudy.com", PASSWORD, uniqueNickname());
    }

    private String uniqueNickname() {
        return "u" + UUID.randomUUID().toString().substring(0, 8);
    }
}
