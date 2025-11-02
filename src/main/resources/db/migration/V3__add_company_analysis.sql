-- Migration to add company_analysis table
CREATE TABLE IF NOT EXISTS company_analysis (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    analyzed_at TIMESTAMP NOT NULL,
    overall_sentiment DOUBLE NOT NULL,
    analysis_json TEXT,
    CONSTRAINT fk_ca_company FOREIGN KEY (company_id) REFERENCES companies(company_id)
);