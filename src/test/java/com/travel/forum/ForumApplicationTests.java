package com.travel.forum;

import com.travel.forum.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ForumApplicationTests {

	@Test
	void contextLoads() {
		new User().setUsername("张三");
	}

}
