package com.kdongd.witudy.service;

import com.kdongd.witudy.domain.Member;
import com.kdongd.witudy.domain.RefreshToken;
import com.kdongd.witudy.dto.request.LoginRequest;
import com.kdongd.witudy.dto.request.ReissueRequest;
import com.kdongd.witudy.dto.request.SignupRequest;
import com.kdongd.witudy.dto.response.MemberResponse;
import com.kdongd.witudy.dto.response.TokenResponse;
import com.kdongd.witudy.exception.BusinessException;
import com.kdongd.witudy.exception.ErrorCode;
import com.kdongd.witudy.repository.MemberRepository;
import com.kdongd.witudy.repository.RefreshTokenRepository;
import com.kdongd.witudy.security.JwtProperties;
import com.kdongd.witudy.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final JwtProperties jwtProperties;

    @Transactional
    public MemberResponse signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
        if (memberRepository.existsByNickname(request.nickname())) {
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
        }

        // 비밀번호는 평문이 아니라 BCrypt로 암호화해서 저장한다.
        Member member = new Member(
                request.email(),
                passwordEncoder.encode(request.password()),
                request.nickname()
        );
        return MemberResponse.from(memberRepository.save(member));
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        // 이메일이 없는 경우와 비밀번호가 틀린 경우를 같은 메시지로 응답한다.
        // (구분해서 알려주면 가입된 이메일인지 알아낼 수 있기 때문)
        Member member = memberRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_LOGIN));

        if (!passwordEncoder.matches(request.password(), member.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_LOGIN);
        }

        String accessToken = jwtProvider.createAccessToken(member.getId());
        String refreshToken = newRefreshToken();
        LocalDateTime expiresAt = refreshTokenExpiresAt();

        // 회원당 리프레시 토큰은 1개: 기존 것이 있으면 교체, 없으면 새로 저장
        refreshTokenRepository.findByMemberId(member.getId())
                .ifPresentOrElse(
                        saved -> saved.rotate(refreshToken, expiresAt),
                        () -> refreshTokenRepository.save(new RefreshToken(member, refreshToken, expiresAt))
                );

        return TokenResponse.of(accessToken, refreshToken, jwtProvider.getAccessTokenValiditySeconds());
    }

    @Transactional
    public TokenResponse reissue(ReissueRequest request) {
        RefreshToken saved = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));

        if (saved.isExpired(LocalDateTime.now())) {
            refreshTokenRepository.delete(saved);
            throw new BusinessException(ErrorCode.EXPIRED_REFRESH_TOKEN);
        }

        // Rotation: 재발급할 때마다 리프레시 토큰도 새 값으로 바꾼다.
        // 이전 리프레시 토큰은 DB에서 사라지므로 탈취되더라도 다시 쓸 수 없다.
        String newRefreshToken = newRefreshToken();
        saved.rotate(newRefreshToken, refreshTokenExpiresAt());

        String accessToken = jwtProvider.createAccessToken(saved.getMember().getId());
        return TokenResponse.of(accessToken, newRefreshToken, jwtProvider.getAccessTokenValiditySeconds());
    }

    // 리프레시 토큰을 삭제한다. 이미 발급된 액세스 토큰은 만료 시간(1시간)까지는 유효하다.
    @Transactional
    public void logout(Long memberId) {
        refreshTokenRepository.deleteByMemberId(memberId);
    }

    // 리프레시 토큰은 JWT가 아닌 임의의 문자열(UUID)로 만들고 DB에서 유효성을 확인한다.
    private String newRefreshToken() {
        return UUID.randomUUID().toString();
    }

    private LocalDateTime refreshTokenExpiresAt() {
        return LocalDateTime.now().plusSeconds(jwtProperties.refreshTokenValiditySeconds());
    }
}
