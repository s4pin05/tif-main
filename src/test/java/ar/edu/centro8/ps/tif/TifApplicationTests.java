package ar.edu.centro8.ps.tif;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:tif-test;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"GH_CLIENT_ID=test-github-client",
		"GH_CLIENT_SECRET=test-github-secret",
		"GOOGLE_CLIENT_ID=test-google-client",
		"GOOGLE_CLIENT_SECRET=test-google-secret",
		"PRIVATE_KEY=test-only-jwt-signing-key-with-at-least-32-characters"
})
class TifApplicationTests {

	@Test
	void contextLoads() {
	}

}
