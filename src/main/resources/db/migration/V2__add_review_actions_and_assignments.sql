-- Migration to add review_actions and review_assignments tables

CREATE TABLE IF NOT EXISTS review_actions (
  action_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  review_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  action_taken VARCHAR(255) NOT NULL,
  resolved BOOLEAN NOT NULL DEFAULT FALSE,
  resolved_at TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ra_review FOREIGN KEY (review_id) REFERENCES reviews(review_id),
  CONSTRAINT fk_ra_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS review_assignments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  review_id BIGINT NOT NULL,
  assigned_to BIGINT NOT NULL,
  assigned_by BIGINT NOT NULL,
  assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ras_review FOREIGN KEY (review_id) REFERENCES reviews(review_id),
  CONSTRAINT fk_ras_assigned_to FOREIGN KEY (assigned_to) REFERENCES users(user_id),
  CONSTRAINT fk_ras_assigned_by FOREIGN KEY (assigned_by) REFERENCES users(user_id)
);
