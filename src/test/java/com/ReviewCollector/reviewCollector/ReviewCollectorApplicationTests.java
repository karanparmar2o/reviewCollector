package com.ReviewCollector.reviewCollector;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import com.ReviewCollector.reviewCollector.repository.ReviewRepository;

@SpringBootTest(properties = "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration")
class ReviewCollectorApplicationTests {

//	@MockBean
//	private ReviewRepository reviewRepository;
//
//	@Test
//	void contextLoads() {
//	}

}
