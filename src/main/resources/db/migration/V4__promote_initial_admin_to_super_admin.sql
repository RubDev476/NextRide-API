UPDATE users
SET role = 'ROLE_SUPER_ADMIN'
WHERE username = 'admin' AND role = 'ROLE_ADMIN';
