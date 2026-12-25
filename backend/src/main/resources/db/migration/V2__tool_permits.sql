-- Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn
CREATE TABLE agentsec_tool_permit (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  applicant VARCHAR(50) NOT NULL,
  external_no VARCHAR(64) NOT NULL,
  agent VARCHAR(50) NOT NULL,
  tool_key VARCHAR(64) NOT NULL,
  release_tag VARCHAR(40) NOT NULL,
  resource VARCHAR(120) NOT NULL,
  operation VARCHAR(12) NOT NULL,
  justification VARCHAR(200) NOT NULL,
  submitted_at DATETIME(6) NOT NULL,
  expires_at DATETIME(6) NOT NULL,
  stage VARCHAR(16) NOT NULL,
  quota INT NOT NULL,
  consumed INT NOT NULL,
  revision BIGINT NOT NULL,
  CONSTRAINT uk_permit_client UNIQUE(applicant,external_no),
  INDEX idx_permit_owner(applicant,id),
  INDEX idx_permit_stage(stage,expires_at)
);
CREATE TABLE agentsec_permit_check (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  permit_id BIGINT NOT NULL,
  sequence_no VARCHAR(64),
  actor VARCHAR(40) NOT NULL,
  logged_at DATETIME(6) NOT NULL,
  action VARCHAR(18) NOT NULL,
  message VARCHAR(200) NOT NULL,
  call_scope VARCHAR(340),
  remaining INT NOT NULL,
  outcome VARCHAR(18) NOT NULL,
  CONSTRAINT uk_permit_action UNIQUE(permit_id,sequence_no),
  CONSTRAINT fk_check_permit FOREIGN KEY(permit_id) REFERENCES agentsec_tool_permit(id),
  INDEX idx_permit_time(permit_id,id)
);
