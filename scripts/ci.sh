#!/usr/bin/env bash
# 心飞到家 · VM 内 CI 执行器
# 说明：所有构建/测试/打包都在虚拟机内执行，本机只负责写代码与远程调试。
# 用法：
#   ./ci.sh                  # 默认：拉源码 + 后端编译打包（最快，约 3-6 分钟）
#   WITH_TESTS=1 ./ci.sh     # 追加后端单测
#   WITH_FRONTEND=1 ./ci.sh  # 追加前端 lint/type-check/build（xfdj-user/test 需要先装依赖）
#   WITH_IMAGE=1 ./ci.sh     # 追加 docker 镜像构建（后台 + 四个前端）
#   WITH_DEPLOY=1 ./ci.sh    # 追加 compose 起后台与四个前端容器（会重建容器，谨慎）
#   FRONTEND_IMAGE_APPS="xfdj-merchant" ./ci.sh   # 只重建某一端的前端镜像
#   WITH_CLEAN=1 ./ci.sh     # 追加“深度清理”（清 7 天前全部未引用镜像+缓存）；默认每次已做轻量回收
#   BRANCH=main ./ci.sh      # 指定分支（默认 main）
set -uo pipefail

export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
export MAVEN_OPTS="${MAVEN_OPTS:--Dfile.encoding=UTF-8 -Xmx1g}"

# Node：直接用 nvm 里最新 v24 的 bin，避免非交互 shell 下 nvm 未加载导致 pnpm 找不到
NODE_BIN=$(ls -d "$HOME"/.nvm/versions/node/v24*/bin 2>/dev/null | sort -V | tail -1)
if [ -n "${NODE_BIN:-}" ]; then export PATH="$NODE_BIN:$PATH"; fi

CI_ROOT=/opt/xfdj/ci
SRC=$CI_ROOT/src
LOGDIR=$CI_ROOT/logs
REPO_URL=${REPO_URL:-https://gitee.com/itxinfei/xfdj.git}
BRANCH=${BRANCH:-main}
RUN_ID=$(date +%Y%m%d-%H%M%S)
RUNLOG=$LOGDIR/ci-$RUN_ID.log
mkdir -p "$LOGDIR"
SUMMARY=""

log()  { echo "[ci] $*" | tee -a "$RUNLOG"; }
stage() { echo "" | tee -a "$RUNLOG"; echo "===== $* =====" | tee -a "$RUNLOG"; }

run() {
  local name="$1"; shift
  local logf="$LOGDIR/stage-$RUN_ID-$(echo "$name" | tr ' /' '__').log"
  local t0=$SECONDS
  log "▶ $name"
  if "$@" >>"$logf" 2>&1; then
    SUMMARY+="PASS  $name  $((SECONDS-t0))s"$'\n'
    log "✔ $name  $((SECONDS-t0))s"
  else
    local rc=$?
    SUMMARY+="FAIL  $name  $((SECONDS-t0))s  (exit=$rc, log: $logf)"$'\n'
    log "✘ $name 失败 (exit=$rc) —— 末尾 20 行："
    tail -20 "$logf" | tee -a "$RUNLOG"
    return $rc
  fi
}

run_soft() {
  local name="$1"; shift
  local logf="$LOGDIR/stage-$RUN_ID-$(echo "$name" | tr ' /' '__').log"
  local t0=$SECONDS
  log "▶ $name （软阶段，失败不影响结果）"
  if "$@" >>"$logf" 2>&1; then
    SUMMARY+="PASS  $name  $((SECONDS-t0))s"$'\n'
    log "✔ $name  $((SECONDS-t0))s"
  else
    SUMMARY+="WARN  $name  $((SECONDS-t0))s  (已知问题，log: $logf)"$'\n'
    log "⚠ $name 未通过（按已知问题记 WARN）"
  fi
}

finish() {
  stage "流水线结果"
  printf '%s' "$SUMMARY" | tee -a "$RUNLOG"
  log "完整日志：$RUNLOG"
}

# ---------- 数据保护：测试只能写 xfdj_test；任何阶段都不许让 dev 库 xfdj 掉行 ----------
. "$CI_ROOT/lib-dbguard.sh"



trap 'finish' EXIT

# ---------- 0 预检 ----------
stage "0. 工具链预检"
java -version 2>&1 | head -3 | tee -a "$RUNLOG"
mvn -v 2>&1 | head -1 | tee -a "$RUNLOG"
if [ "${WITH_FRONTEND:-0}" = "1" ]; then
  if [ -s "$HOME/.nvm/nvm.sh" ]; then . "$HOME/.nvm/nvm.sh" >/dev/null 2>&1; nvm use 24 >/dev/null 2>&1; fi
  node -v | tee -a "$RUNLOG"; pnpm -v | tee -a "$RUNLOG"
fi

# 全流程起点快照：CI 结束后任何表掉行都视为数据事故
SNAP_START=$LOGDIR/dbcount-$RUN_ID-start.txt
if snapshot_dev_db "$SNAP_START" 2>/dev/null; then
  log "dev 库起点快照：$(wc -l < "$SNAP_START") 张表"
else
  rm -f "$SNAP_START"
  log "⚠ 连不上 dev 库，本次不做数据完整性检查"
fi

# ---------- 1 取源码 ----------
stage "1. 拉取源码（$BRANCH）"
if [ -d "$SRC/.git" ]; then
  # 工作克隆的 origin 必须跟着本次 REPO_URL 走，否则换远端（Gitee↔Gitea）后会一直拉旧源
  run "git remote set-url" bash -c "cd '$SRC' && git remote set-url origin '$REPO_URL'"
  run "git fetch+reset" bash -c "cd '$SRC' && git fetch --prune origin && git reset --hard origin/$BRANCH && git clean -fd -e node_modules"
else
  run "git clone" bash -c "mkdir -p '$CI_ROOT' && git clone --branch '$BRANCH' '$REPO_URL' '$SRC'"
fi
log "commit: $(cd "$SRC" && git log -1 --format='%h %ad %s' --date=short)"

# ---------- 2 后端编译打包 ----------
stage "2. 后端编译 + 打包（mvn -Dmaven.test.skip=true package）"
# 跳过测试的编译与执行：这是「能不能打包」的门禁，测试门禁在阶段 3。
# 用 -DskipTests 仍会编译测试类，测试代码临时不一致会把打包阶段一起带红，看不出真正的编译问题。
run "backend package" bash -c "cd '$SRC/xfdj-server' && mvn -B -Dmaven.test.skip=true clean package"
JAR="$SRC/xfdj-server/xfdj-bootstrap/target/xfdj-bootstrap-1.0.0-SNAPSHOT.jar"
if [ -f "$JAR" ]; then log "产物: $JAR ($(du -h "$JAR" | cut -f1))"; else log "未找到 jar：$JAR"; fi

# ---------- 3 后端单测（隔离库，绝不碰 dev 库 xfdj） ----------
if [ "${WITH_TESTS:-0}" = "1" ]; then
  stage "3. 后端单测（DB 指向 ${TEST_DB}，与 dev 库物理隔离）"
  SNAP_BEFORE=$LOGDIR/dbcount-$RUN_ID-before-test.txt
  if snapshot_dev_db "$SNAP_BEFORE"; then
    log "测试前 dev 库快照：$(wc -l < "$SNAP_BEFORE") 张表"
  else
    log "⚠ 取不到 dev 库快照，仍会跑测试（结果里不会有数据完整性检查）"
    rm -f "$SNAP_BEFORE"
  fi
  # 关键：把 DB_URL 指到 xfdj_test。万一将来有人加了 Spring 上下文测试，
  # Flyway 也只会在测试库建表，不会落到 dev 库上。
  run "backend test" env SPRING_PROFILES_ACTIVE=test \
      DB_URL="$TEST_DB_URL" DB_USER=xfdj_app DB_PASS=admin123 \
      bash -c "cd '$SRC/xfdj-server' && mvn -B test"
  if [ -f "$SNAP_BEFORE" ]; then
    run "dev 库数据完整性（测试阶段）" check_data_loss "$SNAP_BEFORE" "$LOGDIR/dbcount-$RUN_ID-after-test.txt"
  fi
fi

# ---------- 4 前端 ----------
if [ "${WITH_FRONTEND:-0}" = "1" ]; then
  stage "4. 前端 lint / type-check / build"
  APPS=${FRONTEND_APPS:-"xfdj-merchant xfdj-admin"}
  for app in $APPS; do
    d="$SRC/frontend/$app"
    [ -f "$d/package.json" ] || { log "跳过 $app（无 package.json）"; continue; }
    # env/ 与 src/types 生成物被 .gitignore 排除，干净克隆里不存在 → 用 VM 本地模板补齐
    if [ -d "$CI_ROOT/env-template/$app" ] && [ ! -d "$d/env" ]; then
      cp -r "$CI_ROOT/env-template/$app" "$d/env"
      log "已注入 env 模板（$app）"
    fi
    run "$app install" bash -c "cd '$d' && pnpm install --frozen-lockfile"
    if grep -q '"init-baseFiles"' "$d/package.json" 2>/dev/null; then
      run "$app init-baseFiles" bash -c "cd '$d' && pnpm init-baseFiles"
    fi
    if grep -q '"build:h5"' "$d/package.json" 2>/dev/null; then
      # uni-app 端：type-check 因 @wot-ui/ui 2.4.0 自带类型缺陷必红（本地同样红），记为软阶段；
      # 门禁改用真实编译产物：H5 + 微信小程序两套构建。
      # 另外 async-component/async-import.d.ts 只在 mp 构建时生成，所以 mp 构建必须排在 type-check 之前。
      run "$app build:mp-weixin" bash -c "cd '$d' && pnpm build:mp-weixin"
      run_soft "$app type-check" bash -c "cd '$d' && pnpm type-check"
      run "$app build:h5" bash -c "cd '$d' && pnpm build:h5"
    else
      run "$app type-check" bash -c "cd '$d' && pnpm type-check"
      # 注意：项目 lint 脚本带 --fix，会在工作区改文件；CI 阶段默认不跑 lint
      [ "${WITH_LINT:-0}" = "1" ] && run "$app lint" bash -c "cd '$d' && pnpm lint"
      run "$app build" bash -c "cd '$d' && pnpm build"
    fi
  done
fi

# ---------- 5 镜像 ----------
if [ "${WITH_IMAGE:-0}" = "1" ]; then
  stage "5. 构建镜像（后台 Java + 四个前端）"
  SEED="$SRC/xfdj-server/xfdj-bootstrap/src/main/resources/db/seed-dev/R__seed_dev.sql"
  # 守卫：MySQL 不支持 `WITH RECURSIVE ... INSERT INTO`，出现这种顺序说明仓库里的 seed 还是坏的
  if [ -f "$SEED" ] && awk '/^INSERT INTO/{ins=1} /^WITH RECURSIVE/ && !ins{exit 1}' "$SEED" 2>/dev/null; then :; else
    log "✘ R__seed_dev.sql 仍是 MySQL 不支持的 \`WITH ... INSERT\` 写法：镜像能构建，但启动时 Flyway 会失败"
    log "  先把修好的迁移发布到 Gitee（或本地源码），再重跑本阶段"
    exit 1
  fi
  run "backend image" bash -c "cd '$SRC' && docker build -f deploy/Dockerfile -t xfdj-server:dev ."
  # 只想重建某一端时用 FRONTEND_IMAGE_APPS="xfdj-merchant" ./ci.sh 覆盖
  for app in ${FRONTEND_IMAGE_APPS:-xfdj-user xfdj-therapist xfdj-merchant xfdj-admin}; do
    d="$SRC/frontend/$app"
    [ -f "$d/Dockerfile" ] || { log "跳过 $app 镜像（无 Dockerfile）"; continue; }
    # uni 端构建需要 env/（被 .gitignore 排除），缺失时用 VM 本地模板补齐
    if [ ! -d "$d/env" ] && [ -d "$CI_ROOT/env-template/$app" ]; then
      cp -r "$CI_ROOT/env-template/$app" "$d/env"
      log "已注入 env 模板（$app）"
    fi
    run "$app image" bash -c "cd '$d' && docker build -t 'xfdj-web-${app#xfdj-}:dev' ."
  done
fi

# ---------- 6 部署 ----------
if [ "${WITH_DEPLOY:-0}" = "1" ]; then
  stage "6. 部署（后台 Java + 四个前端容器）"
  # 密钥文件放仓库外（clone 里没有 .env），compose 用 --env-file 指过去
  STACK_ENV="${CI_STACK_ENV:-$CI_ROOT/stack.env}"
  ENVARG=""
  [ -f "$STACK_ENV" ] && ENVARG="--env-file $STACK_ENV"
  # --force-recreate：构建会把 tag 指到新镜像 ID，容器若不复建就还停在旧 ID 上，
  # 那个 ID 变成无 tag 的悬空镜像，`docker ps` 的 IMAGE 列会只剩一串哈希（看起来像"名字乱码"）
  run "compose up backend" bash -c "cd '$SRC/deploy' && docker compose $ENVARG -f docker-compose.single.yml -f docker-compose.vm.yml up -d --no-deps --force-recreate app"
  run "compose up web" bash -c "cd '$SRC/deploy' && docker compose $ENVARG -f docker-compose.single.yml -f docker-compose.vm.yml --profile web up -d --no-deps --force-recreate web-user web-therapist web-merchant web-admin"
  run "health backend" bash -c 'for i in $(seq 1 30); do curl -fsS http://127.0.0.1:8080/actuator/health | grep -q "\"status\":\"UP\"" && echo UP && break; sleep 2; done; curl -fsS http://127.0.0.1:8080/actuator/health >/dev/null'
  run "health web" bash -c '
    fail=0
    # 四个前端 nginx 都在服务根上提供 /health（不放在 /h5 下，避免回退到 index.html 造成假 200）
    for port in 8081 8082 8083 8084; do
      ok=0
      for i in $(seq 1 15); do
        if curl -fsS "http://127.0.0.1:${port}/health" >/dev/null 2>&1; then ok=1; echo "  :${port}/health -> ok"; break; fi
        sleep 2
      done
      [ "$ok" = "1" ] || { echo "  :${port}/health -> 失败"; fail=1; }
    done
    exit $fail'
fi

# ---------- 7 全流程数据完整性 ----------
if [ -f "$SNAP_START" ]; then
  stage "7. dev 库数据完整性（全流程不得掉行）"
  run "data integrity" check_data_loss "$SNAP_START" "$LOGDIR/dbcount-$RUN_ID-end.txt"
fi

# ---------- 8 清理（默认每次构建后轻量回收，防“每次构建都留垃圾”） ----------
# 根因：WITH_IMAGE 重建 :dev 镜像时，旧镜像 ID 变成 <none>:<none> 悬空镜像；
# docker build 每层都进 Build Cache（曾积到 92 条 / 5GB+）。VM 盘仅 97G，长期必爆。
# 默认每次收尾做“安全回收”（只动未被引用/悬空的资源，不影响 12 个运行容器）：
#   - docker image prune -af              删全部未使用镜像（含重建 :dev 产生的旧 ID、mirror 重复拉取的 base 镜像），不影响运行容器
#   - docker builder prune -af              清全部未引用构建缓存（当前 :dev 镜像引用的层会保留，不影响复用）
#   - docker container prune -f           删已退出容器（运行中的不受影响）
#   - 日志轮转：删 14 天前的 ci/stage/dbcount 日志
#   - 非前端构建时顺手清掉 frontend node_modules（默认 CI 不构建前端，1.1GB 是死重）
# WITH_CLEAN=1 额外做深度清理（清 7 天前的全部未引用镜像+缓存）。
stage "8. 收尾清理（防构建垃圾堆积）"
run "docker image prune" docker image prune -af
run "docker builder prune" docker builder prune -af
run "docker container prune" docker container prune -f
run "日志轮转" bash -c "find '$LOGDIR' -type f \( -name '*.log' -o -name 'dbcount-*.txt' \) -mtime +14 -delete; echo \"保留日志文件：$(ls '$LOGDIR' 2>/dev/null | wc -l) 个\""
if [ "${WITH_FRONTEND:-0}" != "1" ]; then
  run "清理 frontend node_modules" bash -c "for d in '$SRC'/frontend/*/; do [ -d \"\${d}node_modules\" ] && rm -rf \"\${d}node_modules\"; done; echo done"
fi
if [ "${WITH_CLEAN:-0}" = "1" ]; then
  stage "8b. 深度清理（WITH_CLEAN=1）"
  run "docker system prune" docker system prune -af --filter until=168h
fi
