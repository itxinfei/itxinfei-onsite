#!/bin/bash
for d in xfdj-server/xfdj-modules/xfdj-*/; do
  n=$(find "$d" -name "*.java" -path "*/src/main/*" | wc -l)
  t=$(find "$d" -name "*.java" -path "*/src/test/*" | wc -l)
  echo "$d main=$n test=$t"
done
echo "---"
for d in xfdj-server/xfdj-common/ xfdj-server/xfdj-starter/ xfdj-server/xfdj-bootstrap/; do
  n=$(find "$d" -name "*.java" -path "*/src/main/*" | wc -l)
  t=$(find "$d" -name "*.java" -path "*/src/test/*" | wc -l)
  echo "$d main=$n test=$t"
done