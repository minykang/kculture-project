package com.kculture.kculture.user;

import com.kculture.kculture.auth.JwtProvider;
import org.springframework.http.HttpHeaders;          // ✅ 추가
import org.springframework.http.ResponseCookie;   // ✅ 추가
import org.springframework.http.ResponseEntity;   // ✅ 추가
import org.springframework.security.core.Authentication;  // ✅ 추가
import org.springframework.security.core.context.SecurityContextHolder; // ✅ 추가
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService service;
    private final JwtProvider jwt;

    public AuthController(UserService service, JwtProvider jwt) {
        this.service = service;
        this.jwt = jwt;
    }

    // 요청 DTO
    public static class RegisterReq {
        private String email; private String password; private String displayName;
        public String getEmail(){return email;} public void setEmail(String v){email=v;}
        public String getPassword(){return password;} public void setPassword(String v){password=v;}
        public String getDisplayName(){return displayName;} public void setDisplayName(String v){displayName=v;}
    }
    public static class LoginReq {
        private String email; private String password;
        public String getEmail(){return email;} public void setEmail(String v){email=v;}
        public String getPassword(){return password;} public void setPassword(String v){password=v;}
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@RequestBody RegisterReq r) {
        var saved = service.register(r.getEmail(), r.getPassword(), r.getDisplayName());
        return ResponseEntity.ok(UserDto.from(saved));
    }

    @PostMapping("/login")
    public ResponseEntity<UserDto> login(@RequestBody LoginReq r) {
        var user = service.login(r.getEmail(), r.getPassword());

        // JWT 생성 → httpOnly 쿠키로 내려주기
        String token = jwt.generate(user.getEmail(), user.getRole().name()); // role이 enum이면 .name()
        ResponseCookie cookie = ResponseCookie.from("AUTH", token)
                .httpOnly(true)
                .secure(false)     // 로컬 http: false / 배포(HTTPS): true
                .sameSite("Lax")   // 다른 도메인(HTTPS) 배포면 None 권장
                .path("/")
                .maxAge(7*24*3600)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString()) // ✅ SET_COOKIE 상수 사용
                .body(UserDto.from(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie clear = ResponseCookie.from("AUTH","")
                .httpOnly(true).secure(false).sameSite("Lax").path("/").maxAge(0).build();
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, clear.toString())   // ✅ 헤더 타입 맞추기
                .build();
    }

    // 로그인 상태 확인 (JwtAuthFilter가 SecurityContext에 email 넣어줌)
    @GetMapping("/me") // ✅ 특수문자 제거 ("/me"만)
    public ResponseEntity<UserDto> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            return ResponseEntity.status(401).build();
        }
        String email = auth.getName();
        var user = service.loadByEmail(email);     // ✅ 서비스에 이 메서드 추가 필요
        return ResponseEntity.ok(UserDto.from(user));
    }
}
