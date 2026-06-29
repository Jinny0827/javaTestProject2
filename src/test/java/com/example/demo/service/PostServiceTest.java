package com.example.demo.service;

import com.example.demo.exception.CertificationCodeNotMatchedException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.UserStatus;
import com.example.demo.model.dto.PostCreateDto;
import com.example.demo.model.dto.PostUpdateDto;
import com.example.demo.model.dto.UserCreateDto;
import com.example.demo.model.dto.UserUpdateDto;
import com.example.demo.repository.PostEntity;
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
        @Sql(value = "/sql/post-service-test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD),
        @Sql(value = "/sql/delete-all-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
})
public class PostServiceTest {

    @Autowired
    private PostService postService;

    @Test
    void getById_존재하는_게시물_내리기() {
        // given
        // when
        PostEntity result = postService.getPostById(1);

        // then
        assertThat(result.getContent()).isEqualTo("helloworld");
        assertThat(result.getWriter().getEmail()).isEqualTo("wonjin@naver.com");
    }

    @Test
    void postCreateDTO를_이용하여_게시물_생성_가능() {
        // given
        PostCreateDto postCreateDto = PostCreateDto.builder()
                .writerId(1)
                .content("asdfasdf")
                .build();
        
        // when
        PostEntity result = postService.create(postCreateDto);
        

        // then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getContent()).isEqualTo("asdfasdf");
        assertThat(result.getCreatedAt()).isGreaterThan(0);

        // assertThat(result.getCertificationCode()).isEqualTo("1,1");
    }

    @Test
    void postUpdateDTO를_이용하여_게시물_수정_가능() {
        // given
        PostUpdateDto postUpdateDto = PostUpdateDto.builder()
                .content("asdfasdf :)")
                .build();

        // when
        postService.update(1, postUpdateDto);

        // then
        PostEntity postEntity = postService.getPostById(1);
        assertThat(postEntity.getContent()).isEqualTo("asdfasdf :)");
        assertThat(postEntity.getModifiedAt()).isGreaterThan(0);

        // assertThat(result.getCertificationCode()).isEqualTo("1,1");
    }
}
