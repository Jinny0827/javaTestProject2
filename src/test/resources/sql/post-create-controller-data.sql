insert into `users` (`email`, `nickname`, `address`, `certification_code`, `status`, `last_login_at`)
values('wonjin@naver.com', 'wonjin', 'Seoul', 'aaaa-aaaa-aaaa-aaaa', 'ACTIVE', 0);

insert into `users` (`email`, `nickname`, `address`, `certification_code`, `status`, `last_login_at`)
values('wonjin1@naver.com', 'wonjin1', 'Seoul', 'aaaa-aaaa-aaaa-aaaab', 'PENDING', 0);

insert into `posts` (`content`, `created_at`, `modified_at`, `user_id`)
values('helloworld', 1231234346, 0, 1)