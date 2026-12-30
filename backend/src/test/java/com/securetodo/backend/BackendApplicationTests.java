package com.securetodo.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
	"jwt.secret=${random.value}${random.value}",
	"app.admin.password="
})
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
