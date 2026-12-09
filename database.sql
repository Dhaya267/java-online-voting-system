CREATE DATABASE IF NOT EXISTS online_voting;
USE online_voting;

CREATE TABLE IF NOT EXISTS voters (
    voter_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(256) NOT NULL,
    password_salt VARCHAR(128) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS candidates (
    candidate_id INT PRIMARY KEY AUTO_INCREMENT,
    candidate_name VARCHAR(100) NOT NULL,
    party_name VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS votes (
    vote_id INT PRIMARY KEY AUTO_INCREMENT,
    voter_id INT NOT NULL UNIQUE,
    candidate_id INT NOT NULL,
    voted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vote_voter FOREIGN KEY (voter_id) REFERENCES voters(voter_id),
    CONSTRAINT fk_vote_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id)
);

INSERT INTO candidates (candidate_name, party_name)
SELECT 'Candidate A', 'Party A'
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE candidate_name = 'Candidate A');

INSERT INTO candidates (candidate_name, party_name)
SELECT 'Candidate B', 'Party B'
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE candidate_name = 'Candidate B');

INSERT INTO candidates (candidate_name, party_name)
SELECT 'Candidate C', 'Party C'
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE candidate_name = 'Candidate C');
