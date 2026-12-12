@echo off
set SPRING_PROFILES_ACTIVE=dev
set DB_URL=jdbc:mysql://192.168.20.88:3306/itxinfei-onsite?useUnicode=true^&characterEncoding=utf8^&serverTimezone=Asia/Shanghai^&useLegacyDatetimeCode=false
set DB_USER=itxinfei-onsite_app
set DB_PASS=admin123
set REDIS_HOST=192.168.20.88
set REDIS_PORT=6379
set REDIS_PASS=123456
cd /d d:\MyCode\itxinfei-onsite\itxinfei-onsite-server
mvn spring-boot:run -pl :itxinfei-onsite-bootstrap > backend-run.log 2>&1