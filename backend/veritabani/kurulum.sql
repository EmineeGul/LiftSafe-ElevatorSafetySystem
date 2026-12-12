\set ON_ERROR_STOP on

-- Bu komutlari postgres veritabanina yonetici olarak baglanip calistirin.
CREATE ROLE liftsafe_user LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS;
CREATE DATABASE liftsafe_db OWNER liftsafe_user;
REVOKE ALL ON DATABASE liftsafe_db FROM PUBLIC;
