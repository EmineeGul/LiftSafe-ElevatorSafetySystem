\getenv password APP_PASSWORD
CREATE ROLE release LOGIN PASSWORD :'password';
ALTER DATABASE release OWNER TO release;
