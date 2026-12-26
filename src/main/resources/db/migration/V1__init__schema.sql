
CREATE SEQUENCE IF NOT EXISTS companies_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS jobs_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS users_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS skills_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS company_memberships_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS educations_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS experiences_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS job_requirements_seq START WITH 1 INCREMENT BY 50;
CREATE EXTENSION IF NOT EXISTS pg_trgm;

--create tables
-- companies
CREATE TABLE companies(
    company_id BIGINT primary key DEFAULT nextval('companies_seq'),
    company_name VARCHAR(100) NOT NULL,
    tagline VARCHAR(140),
    industry VARCHAR(50) NOT NULL,
    location VARCHAR(100) NOT NULL,
    company_description VARCHAR(200) NOT NULL,
    open_jobs_count INT NOT NULL DEFAULT 0,
    employees_count INT NOT NULL DEFAULT 0
);

-- jobs
CREATE TABLE jobs(
    job_id BIGINT primary key DEFAULT nextval('jobs_seq'),
    job_title VARCHAR(150) NOT NULL,
    job_description VARCHAR(500) NOT NULL,
    salary NUMERIC(12,2) CHECK(salary>=0),
    company_id BIGINT NOT NULL REFERENCES companies(company_id),
    job_url TEXT UNIQUE NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    location VARCHAR(100) NOT NULL,
    workplace_type VARCHAR(20) NOT NULL,
    employment_type VARCHAR(20) NOT NULL,
    experience_level VARCHAR(20) NOT NULL,
    required_skills_count INT NOT NULL DEFAULT 0,
    skills_stale_since TIMESTAMPTZ,
    skills_failures INT NOT NULL DEFAULT 0
);

-- users
  CREATE TABLE users(
       user_id BIGINT primary key DEFAULT nextval('users_seq'),
       email VARCHAR(50) NOT NULL,
       first_name VARCHAR(50) NOT NULL,
       last_name VARCHAR(50) NOT NULL,
       username VARCHAR(50),
       password_hash VARCHAR(72) NOT NULL,

       CONSTRAINT user_email_constraint UNIQUE(email),
       CONSTRAINT username_constraint UNIQUE(username)
  );

-- company_memberships
CREATE TABLE company_memberships(
    membership_id BIGINT primary key DEFAULT nextval('company_memberships_seq'),
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    company_id BIGINT NOT NULL REFERENCES companies(company_id),
    role VARCHAR(50) NOT NULL,
    UNIQUE(user_id,company_id)
);

-- candidate_profiles
CREATE TABLE candidate_profiles(
     profile_id BIGINT primary key REFERENCES users(user_id) ON DELETE CASCADE,
     headline VARCHAR (100),
     summary TEXT,
     search_status VARCHAR(50)
 );

-- skills
CREATE TABLE skills(
     skill_id BIGINT primary key DEFAULT nextval('skills_seq'),
     skill_name VARCHAR(50) NOT NULL UNIQUE
 );

 -- profile_skills

CREATE TABLE profile_skills(
    profile_id BIGINT REFERENCES candidate_profiles(profile_id) ON DELETE CASCADE,
    skill_id BIGINT REFERENCES skills(skill_id) ON DELETE CASCADE,
    primary key(profile_id,skill_id)
);

-- educations
CREATE TABLE educations(
    education_id BIGINT primary key DEFAULT nextval('educations_seq'),
    profile_id BIGINT NOT NULL references candidate_profiles(profile_id) ON DELETE CASCADE,
    institution_name VARCHAR(120) NOT NULL,
    degree_type VARCHAR(50) NOT NULL,
    field_of_study VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL
);

CREATE UNIQUE INDEX uq_educations_no_duplicates
    ON educations (
                   profile_id,
                   LOWER(TRIM(institution_name)),
                   COALESCE(LOWER(TRIM(degree_type)), ''),
                   COALESCE(LOWER(TRIM(field_of_study)), ''),
                   start_date
        );

-- experiences
CREATE TABLE experiences(
   experience_id BIGINT primary key DEFAULT nextval('experiences_seq'),
   profile_id BIGINT NOT NULL REFERENCES candidate_profiles(profile_id) ON DELETE CASCADE,
   job_title VARCHAR(50) NOT NULL,
   company_id BIGINT REFERENCES companies(company_id),
   company_name_raw VARCHAR(100),
   location VARCHAR(50),
   start_date DATE NOT NULL,
   end_date DATE,
   is_current BOOLEAN NOT NULL DEFAULT FALSE,
   description TEXT NOT NULL
);

CREATE UNIQUE INDEX uq_experiences_no_duplicates
    ON experiences (
                    profile_id,
                    LOWER(TRIM(job_title)),
                    COALESCE(company_id::text, LOWER(TRIM(company_name_raw))),
                    start_date
        );

-- job skills
CREATE TABLE job_skills(
   job_id BIGINT NOT NULL REFERENCES jobs(job_id) ON DELETE CASCADE,
   skill_id BIGINT NOT NULL REFERENCES skills(skill_id) ON DELETE CASCADE,
   primary key(job_id,skill_id)
);

-- job requirements
CREATE TABLE job_requirements(
   requirement_id BIGINT primary key DEFAULT nextval('job_requirements_seq'),
   job_id BIGINT NOT NULL REFERENCES jobs(job_id) ON DELETE CASCADE,
   requirement_type VARCHAR(50) NOT NULL,
   display_order INT NOT NULL,
   content TEXT NOT NULL
);


-- indexes
-- jobs
CREATE index idx_jobs_salary ON jobs (salary DESC NULLS FIRST,job_id DESC);
CREATE index idx_companies_id ON jobs (company_id);
CREATE INDEX idx_jobs_title_trgm ON jobs USING gin (LOWER(job_title) gin_trgm_ops);
CREATE INDEX jobs_skills_stale_idx ON jobs (skills_stale_since)
    WHERE skills_stale_since IS NOT NULL;
CREATE INDEX idx_jobs_location_salary ON jobs(LOWER(location),salary DESC NULLS FIRST,job_id DESC );
CREATE INDEX idx_jobs_workplace_type_salary ON jobs(workplace_type,salary DESC NULLS FIRST,job_id DESC );
CREATE INDEX idx_jobs_employment_type_salary ON jobs(employment_type,salary DESC NULLS FIRST,job_id DESC );
CREATE INDEX idx_jobs_experience_level_salary ON jobs(experience_level,salary DESC NULLS FIRST,job_id DESC );

-- job skills
CREATE index idx_job_skill_id ON job_skills (skill_id,job_id);
CREATE INDEX idx_jobs_skill_count_id ON jobs (required_skills_count, job_id) WHERE required_skills_count > 0;

-- companies
CREATE INDEX idx_companies_name ON companies (company_name);
CREATE INDEX idx_companies_name_trgm ON companies USING gin (LOWER(company_name) gin_trgm_ops);
CREATE INDEX idx_companies_location_trgm ON companies USING gin(LOWER(location) gin_trgm_ops);
CREATE INDEX idx_companies_industry ON companies (industry);
CREATE INDEX idx_companies_location ON companies (LOWER(location));
CREATE INDEX idx_companies_industry_id ON companies(industry,company_id DESC);
-- company_memberships
CREATE INDEX idx_company_memberships_company_id ON company_memberships(company_id);
-- users
CREATE INDEX idx_users_first_name_id ON users (first_name, user_id);
CREATE INDEX idx_users_last_name_id ON users (last_name, user_id);
CREATE INDEX idx_users_username_trgm   ON users USING gin (lower(username)   gin_trgm_ops);
CREATE INDEX idx_users_first_name_trgm ON users USING gin (lower(first_name) gin_trgm_ops);
CREATE INDEX idx_users_last_name_trgm  ON users USING gin (lower(last_name)  gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_users_upper_email ON users (UPPER(email));

CREATE INDEX idx_users_covering
ON users(user_id) INCLUDE(first_name,last_name);

-- job requirements
CREATE INDEX   idx_job_requirements ON job_requirements(job_id);
-- skills
CREATE UNIQUE INDEX IF NOT EXISTS idx_skills_lower_name ON skills (LOWER(skill_name));

-- profile skills
CREATE INDEX idx_profile_skills_skill_profile
ON profile_skills(skill_id,profile_id);

-- candidate profiles
CREATE INDEX idx_profile_coverage
ON candidate_profiles(profile_id) INCLUDE(headline,search_status);

CREATE INDEX idx_candidate_profiles_headline_trgm
ON candidate_profiles USING gin(lower(headline) gin_trgm_ops);

-- job skill trigger
CREATE OR REPLACE FUNCTION sync_job_required_skills_count()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
UPDATE jobs j
SET required_skills_count = j.required_skills_count + sub.cnt
    FROM (
            SELECT job_id, COUNT(*) AS cnt
            FROM new_rows
            GROUP BY job_id
        ) sub
WHERE j.job_id = sub.job_id;

ELSIF TG_OP = 'DELETE' THEN
UPDATE jobs j
SET required_skills_count = GREATEST(0, j.required_skills_count - sub.cnt)
    FROM (
            SELECT job_id, COUNT(*) AS cnt
            FROM old_rows
            GROUP BY job_id
        ) sub
WHERE j.job_id = sub.job_id;
END IF;

RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_job_skills_insert
    AFTER INSERT ON job_skills
    REFERENCING NEW TABLE AS new_rows
FOR EACH STATEMENT EXECUTE FUNCTION sync_job_required_skills_count();

CREATE TRIGGER trg_job_skills_delete
    AFTER DELETE ON job_skills
    REFERENCING OLD TABLE AS old_rows
FOR EACH STATEMENT EXECUTE FUNCTION sync_job_required_skills_count();

-- company job count trigger
CREATE OR REPLACE FUNCTION company_job_count()
RETURNS TRIGGER AS $$
BEGIN
       IF TG_OP='INSERT' THEN
UPDATE companies c
SET open_jobs_count=c.open_jobs_count+sub.cnt
     FROM (
           SELECT company_id,COUNT(*) AS cnt
           FROM new_rows
           GROUP BY company_id
     )sub
WHERE c.company_id=sub.company_id;

ELSIF TG_OP='DELETE' THEN
UPDATE companies c
SET open_jobs_count=GREATEST(0,c.open_jobs_count-sub.cnt)
   FROM(
       SELECT company_id,COUNT(*) AS cnt
       FROM old_rows
       GROUP BY company_id
   )sub
WHERE c.company_id=sub.company_id;
END IF;
RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_company_job_count_insert
    AFTER INSERT  ON jobs
    REFERENCING NEW TABLE AS new_rows
FOR EACH STATEMENT EXECUTE FUNCTION company_job_count();

CREATE TRIGGER trg_company_job_count_delete
    AFTER DELETE ON jobs
    REFERENCING  OLD TABLE  AS old_rows
FOR EACH STATEMENT EXECUTE FUNCTION company_job_count();

-- company membership count
CREATE OR REPLACE FUNCTION company_members_count()
RETURNS TRIGGER AS $$
BEGIN
   IF TG_OP='INSERT' THEN
UPDATE companies c
SET employees_count=c.employees_count+sub.cnt
FROM(
    SELECT company_id,COUNT(*) AS cnt
    FROM new_rows
    GROUP BY company_id
)sub
WHERE c.company_id=sub.company_id;
ELSIF TG_OP='DELETE' THEN
UPDATE companies c
SET employees_count=GREATEST(c.employees_count-sub.cnt)
FROM(
    SELECT company_id,COUNT(*) AS cnt
    FROM old_rows
    GROUP BY company_id
)sub
WHERE c.company_id=sub.company_id;
END IF;
RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_company_member_added
     AFTER INSERT ON company_memberships
     REFERENCING NEW TABLE AS new_rows
FOR EACH STATEMENT EXECUTE FUNCTION company_members_count();

CREATE TRIGGER trg_company_member_removed
    AFTER DELETE ON company_memberships
    REFERENCING OLD TABLE AS old_rows
FOR EACH STATEMENT EXECUTE FUNCTION company_members_count();

