@echo off
set SPRING_PROFILES_ACTIVE=dev
set DB_URL=jdbc:mysql://192.168.20.131:3306/xfdj?useUnicode=true^&characterEncoding=utf8^&serverTimezone=Asia/Shanghai^&useLegacyDatetimeCode=false
set DB_USER=xfdj_app
set DB_PASS=xfdj_app_dev_2026
set REDIS_HOST=192.168.20.131
set REDIS_PORT=6379
set REDIS_PASS=xfdj_redis_dev_2026
cd /d d:\MyCode\xfdj\xfdj-server
mvn spring-boot:run -pl :xfdj-bootstrap > backend-run.log 2>&1