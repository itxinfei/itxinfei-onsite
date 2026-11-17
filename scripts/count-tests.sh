#!/bin/bash
echo "=== test file count per module ==="
for d in xfdj-server/xfdj-modules/xfdj-*/; do
  n=$(grep -rl "@Test" "${d}src/test" 2>/dev/null | wc -l)
  echo "$d: $n test files"
done
echo "=== bootstrap tests ==="
grep -rl "@Test" xfdj-server/xfdj-bootstrap/src/test 2>/dev/null | wc -l
echo "=== total @Test count ==="
grep -r "@Test" xfdj-server --include="*.java" -l 2>/dev/null | xargs grep -c "@Test" 2>/dev/null | awk -F: '{s+=$2} END {print s}'