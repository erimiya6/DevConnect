#!/usr/bin/env bash
# DevConnect API — curl smoke test
#
# Usage:
#   1. Start PostgreSQL and the application.
#   2. Seed the reference skills once: psql ... -f database/seed.sql
#   3. Run:  BASE_URL=http://localhost:8080 ./scripts/smoke-test.sh
#
# No credentials are used or stored here; this script only talks HTTP to the
# running application. It creates uniquely named records so it can be re-run.

set -uo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
RUN="$(date +%s)"
SKILL_NAME="SmokeSkill-${RUN}"
PASS=0
FAIL=0

pass() { PASS=$((PASS + 1)); printf '  PASS  %s\n' "$1"; }
fail() { FAIL=$((FAIL + 1)); printf '  FAIL  %s\n' "$1"; }

# expect <label> <expected-status> <method> <path> [json-body]
expect() {
  local label="$1" want="$2" method="$3" path="$4" body="${5:-}"
  local out status
  if [ -n "$body" ]; then
    out="$(curl -sS -X "$method" "$BASE_URL$path" \
      -H 'Content-Type: application/json' -d "$body" -w '\n%{http_code}')"
  else
    out="$(curl -sS -X "$method" "$BASE_URL$path" -w '\n%{http_code}')"
  fi
  status="$(printf '%s' "$out" | tail -n 1)"
  RESP_BODY="$(printf '%s' "$out" | sed '$d')"
  if [ "$status" = "$want" ]; then
    pass "$label ($status)"
  else
    fail "$label (expected $want, got $status) -> $RESP_BODY"
  fi
}

json_field() { printf '%s' "$RESP_BODY" | sed -n "s/.*\"$1\":\([0-9]*\).*/\1/p" | head -n 1; }

printf '\nDevConnect smoke test — %s\n\n' "$BASE_URL"

printf 'Health\n'
expect 'GET /health' 200 GET /health

printf '\nSkills\n'
expect 'POST /api/v1/skills' 201 POST /api/v1/skills \
  "{\"name\":\"$SKILL_NAME\",\"category\":\"Smoke\"}"
SKILL_ID="$(json_field skillId)"
if [ -n "$SKILL_ID" ]; then pass "skill id resolved ($SKILL_ID)"; else fail "skill id missing"; fi
expect 'GET /api/v1/skills' 200 GET /api/v1/skills
expect 'duplicate skill -> 409' 409 POST /api/v1/skills \
  "{\"name\":\"$SKILL_NAME\",\"category\":\"Smoke\"}"

printf '\nDevelopers\n'
expect 'POST /api/v1/developers' 201 POST /api/v1/developers \
  "{\"name\":\"Smoke Developer\",\"email\":\"smoke.$RUN@example.com\",\"phoneNumber\":\"+91 90000 $RUN\",\"bio\":\"Created by smoke-test.sh\",\"yearsOfExperience\":2,\"skillIds\":[$SKILL_ID]}"
DEV_ID="$(json_field developerId)"
if [ -n "$DEV_ID" ]; then pass "developer id resolved ($DEV_ID)"; else fail "developer id missing"; fi
expect 'GET /api/v1/developers' 200 GET /api/v1/developers
expect "GET /api/v1/developers/$DEV_ID" 200 GET "/api/v1/developers/$DEV_ID"
expect 'GET unknown developer -> 404' 404 GET /api/v1/developers/999999
expect 'PUT developer' 200 PUT "/api/v1/developers/$DEV_ID" \
  "{\"name\":\"Smoke Developer\",\"email\":\"smoke.$RUN@example.com\",\"phoneNumber\":\"+91 90000 $RUN\",\"bio\":\"Updated by smoke-test.sh\",\"yearsOfExperience\":3}"
expect 'PATCH developer (city only)' 200 PATCH "/api/v1/developers/$DEV_ID" '{"city":"Smoke City"}'
expect 'PATCH required field null -> 400' 400 PATCH "/api/v1/developers/$DEV_ID" '{"name":null}'
expect 'search developers by skill' 200 GET "/api/v1/developers/search?skill=$SKILL_NAME"

printf '\nProjects\n'
expect 'POST /api/v1/projects' 201 POST /api/v1/projects \
  "{\"title\":\"Smoke Project $RUN\",\"description\":\"Created by smoke-test.sh\",\"status\":\"OPEN\",\"ownerId\":$DEV_ID,\"skillIds\":[$SKILL_ID]}"
PROJ_ID="$(json_field projectId)"
if [ -n "$PROJ_ID" ]; then pass "project id resolved ($PROJ_ID)"; else fail "project id missing"; fi
expect 'GET /api/v1/projects' 200 GET /api/v1/projects
expect "GET /api/v1/projects/$PROJ_ID" 200 GET "/api/v1/projects/$PROJ_ID"
expect 'GET unknown project -> 404' 404 GET /api/v1/projects/999999
expect 'PUT project' 200 PUT "/api/v1/projects/$PROJ_ID" \
  "{\"title\":\"Smoke Project $RUN v2\",\"description\":\"Updated by smoke-test.sh\",\"status\":\"IN_PROGRESS\"}"
expect 'PATCH project (status only)' 200 PATCH "/api/v1/projects/$PROJ_ID" '{"status":"COMPLETED"}'
expect 'PATCH project title null -> 400' 400 PATCH "/api/v1/projects/$PROJ_ID" '{"title":null}'
expect 'search projects by skill' 200 GET "/api/v1/projects/search?skill=$SKILL_NAME"
expect 'GET projects by developer' 200 GET "/api/v1/projects/developer/$DEV_ID"
expect 'GET projects by unknown developer -> 404' 404 GET /api/v1/projects/developer/999999

printf '\nErrors\n'
expect 'malformed JSON -> 400' 400 POST /api/v1/developers '{"name":'
expect 'unknown path -> 404' 404 GET /api/v1/does-not-exist
expect 'DELETE not allowed -> 405' 405 DELETE "/api/v1/developers/$DEV_ID"

printf '\nTotal: %d passed, %d failed\n' "$PASS" "$FAIL"
[ "$FAIL" -eq 0 ]
