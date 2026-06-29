package com.example.demo.service;

import com.example.demo.exception.CertificationCodeNotMatchedException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.UserStatus;
import com.example.demo.model.dto.UserCreateDto;
import com.example.demo.model.dto.UserUpdateDto;
import com.example.demo.repository.UserEntity;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlGroup;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

import static org.mockito.ArgumentMatchers.any;

@SpringBootTest
@SqlGroup({
        @Sql(value = "/sql/user-service-test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD),
        @Sql(value = "/sql/delete-all-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
})
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @MockBean
    private JavaMailSender mailSender;

    @Test
    void getByEmail은_ACTIVE_상태인유저를찾아올수있다() {
        // given
        String email = "wonjin@naver.com";

        // when
        UserEntity result = userService.getByEmail(email);

        // then
        assertThat(result.getNickname()).isEqualTo("wonjin");
    }

    @Test
    void getByEmail은_PENDING_상태인유저를찾아올수있다() {
        // given
        String email = "wonjin1@naver.com";

        // when
        // then
        assertThatThrownBy(() -> {
            UserEntity result = userService.getByEmail(email);
        }).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getByID는_ACTIVE_상태인유저를찾아올수있다() {
        // given
        // when
        UserEntity result = userService.getById(1);

        // then
        assertThat(result.getNickname()).isEqualTo("wonjin");
    }

    @Test
    void getByID는_PENDING_상태인유저를찾아올수있다() {
        // given
        String id = "wonjin1";

        // when
        // then
        assertThatThrownBy(() -> {
            UserEntity result = userService.getById(2);
        }).isInstanceOf(ResourceNotFoundException.class);
    }


    @Test
    void userCreateDTO를_이용하여_유저_생성_가능() {
        // given
        UserCreateDto userCreateDto = UserCreateDto.builder()
                .email("wonjin2@naver.com")
                .address("Seoul")
                .nickname("wonjin2")
                .build();
        
        // 메일 전송 우회 위해 Mockito 이용
        BDDMockito.doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        // when
        UserEntity result = userService.create(userCreateDto);
        

        // then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getStatus()).isEqualTo(UserStatus.PENDING);
        // assertThat(result.getCertificationCode()).isEqualTo("1,1");
    }

    @Test
    void userUpdateDTO를_이용하여_유저_수정_가능() {
        // given
        UserUpdateDto userUpdateDto = UserUpdateDto.builder()
                .address("Busan")
                .nickname("wonjin22")
                .build();

        // 메일 전송 우회 위해 Mockito 이용
        BDDMockito.doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        // when
        userService.update(1, userUpdateDto);


        // then
        UserEntity userEntity = userService.getById(1);
        assertThat(userEntity.getId()).isNotNull();
        assertThat(userEntity.getAddress()).isEqualTo("Busan");
        assertThat(userEntity.getNickname()).isEqualTo("wonjin22");

        // assertThat(result.getCertificationCode()).isEqualTo("1,1");
    }

    @Test
    void user를_로그인하여_로그인_시간_변경() {
        // given
        UserUpdateDto userUpdateDto = UserUpdateDto.builder()
                .address("Busan")
                .nickname("wonjin22")
                .build();

        // when
        userService.login(1);

        // then
        UserEntity userEntity = userService.getById(1);
        assertThat(userEntity.getLastLoginAt()).isGreaterThan(0L);

        // assertThat(result.getCertificationCode()).isEqualTo("1,1");
    }

    @Test
    void PENDING_상태의_사용자는_인증코드로_ACTIVE_시킬수있다() {
        // given
        // when
        userService.verifyEmail(2, "aaaa-aaaa-aaaa-aaaab");

        // then
        UserEntity userEntity = userService.getById(2);
        assertThat(userEntity.getStatus()).isEqualTo(UserStatus.ACTIVE);

        // assertThat(result.getCertificationCode()).isEqualTo("1,1");
    }

    @Test
    void PENDING_상태의_사용자는_잘못된_인증코드로_ACTIVE_실패() {
        // given
        // when
        // then
        assertThatThrownBy(() -> {
            userService.verifyEmail(2, "aaaa-aaaa-aaaa-aaaac");
        }).isInstanceOf(CertificationCodeNotMatchedException.class);

        // assertThat(result.getCertificationCode()).isEqualTo("1,1");
    }
}
