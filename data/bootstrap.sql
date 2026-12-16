\set ON_ERROR_STOP on
\prompt 'Owner name: ' owner_name
\prompt 'CPF: ' owner_cpf
\prompt 'Email: ' owner_email
\prompt 'BCrypt hash: ' owner_hash
BEGIN;
LOCK TABLE employees IN ACCESS EXCLUSIVE MODE;
INSERT INTO employees (name, cpf, email, password, role_id, status, owner)
SELECT :'owner_name', :'owner_cpf', :'owner_email', :'owner_hash', id, true, true
FROM roles WHERE name = 'MANAGER' AND NOT EXISTS (SELECT FROM employees)
    AND :'owner_hash' ~ '^\$2[aby]\$[0-9]{2}\$[./A-Za-z0-9]{53}$'
    AND :'owner_cpf' ~ '^[0-9]{11}$' AND trim(:'owner_name') <> '' AND :'owner_email' LIKE '_%@_%._%';
\if :ROW_COUNT
COMMIT;
\else
ROLLBACK;
\echo 'Invalid input or database already populated'
\quit
\endif
