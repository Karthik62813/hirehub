#!/usr/bin/env bash
# End-to-end smoke test for the HireHub API.
# Runs the full recruitment flow + checks the security rules.
# Usage:  bash smoke-test.sh        (app must be running on :8080)
set -u
BASE=${BASE:-http://localhost:8080}

# --- tiny JSON extractors (no jq dependency) ---
str_val() { sed -n "s/.*\"$1\":\"\([^\"]*\)\".*/\1/p"; }   # string field
num_val() { sed -n "s/.*\"$1\":\([0-9][0-9]*\).*/\1/p"; }  # numeric field

pass=0; fail=0
check() { # check "label" expected_substring actual
  if echo "$3" | grep -q "$2"; then echo "  PASS  $1"; pass=$((pass+1));
  else echo "  FAIL  $1  (wanted '$2')"; echo "        got: $3"; fail=$((fail+1)); fi
}

echo "== 1. Register recruiter & candidate =="
R=$(curl -s -X POST $BASE/api/auth/register -H "Content-Type: application/json" \
   -d '{"email":"rita@hirehub.com","password":"secret123","fullName":"Rita Recruiter","role":"RECRUITER"}')
RTOK=$(echo "$R" | str_val token); check "recruiter registered" '"role":"RECRUITER"' "$R"
C=$(curl -s -X POST $BASE/api/auth/register -H "Content-Type: application/json" \
   -d '{"email":"carl@hirehub.com","password":"secret123","fullName":"Carl Candidate","role":"CANDIDATE"}')
CTOK=$(echo "$C" | str_val token); check "candidate registered" '"role":"CANDIDATE"' "$C"

echo "== 2. Recruiter posts a job =="
J=$(curl -s -X POST $BASE/api/jobs -H "Authorization: Bearer $RTOK" -H "Content-Type: application/json" \
   -d '{"title":"Java Backend Developer","description":"Spring Boot microservices role","location":"Visakhapatnam","skills":"Java,Spring Boot,AWS","employmentType":"FULL_TIME","minSalary":600000,"maxSalary":1200000}')
JOBID=$(echo "$J" | num_val id); check "job created (201 body)" '"status":"OPEN"' "$J"
echo "     jobId=$JOBID"

echo "== 3. Public search (no token) =="
S=$(curl -s "$BASE/api/jobs?q=java"); check "search finds the job" 'Java Backend Developer' "$S"
S2=$(curl -s "$BASE/api/jobs/$JOBID"); check "get job by id" 'Visakhapatnam' "$S2"

echo "== 4. Candidate applies =="
A=$(curl -s -X POST $BASE/api/applications -H "Authorization: Bearer $CTOK" -H "Content-Type: application/json" \
   -d "{\"jobId\":$JOBID,\"coverLetter\":\"I love Spring Boot\"}")
APPID=$(echo "$A" | num_val id); check "application created" '"status":"APPLIED"' "$A"
echo "     applicationId=$APPID"

echo "== 5. Duplicate application blocked =="
A2=$(curl -s -X POST $BASE/api/applications -H "Authorization: Bearer $CTOK" -H "Content-Type: application/json" \
   -d "{\"jobId\":$JOBID,\"coverLetter\":\"again\"}")
check "second apply rejected" 'already applied' "$A2"

echo "== 6. Candidate views own applications =="
MA=$(curl -s $BASE/api/applications/mine -H "Authorization: Bearer $CTOK")
check "my applications lists it" 'Java Backend Developer' "$MA"

echo "== 7. Recruiter views applicants =="
AP=$(curl -s "$BASE/api/applications/job/$JOBID" -H "Authorization: Bearer $RTOK")
check "recruiter sees applicant" 'Carl Candidate' "$AP"

echo "== 8. Recruiter advances pipeline =="
US=$(curl -s -X PATCH "$BASE/api/applications/$APPID/status" -H "Authorization: Bearer $RTOK" \
   -H "Content-Type: application/json" -d '{"status":"SHORTLISTED"}')
check "status -> SHORTLISTED" '"status":"SHORTLISTED"' "$US"

echo "== 9. Security: role & auth enforcement =="
NP=$(curl -s -o /dev/null -w "%{http_code}" -X POST $BASE/api/jobs -H "Content-Type: application/json" \
   -d '{"title":"x","description":"y","location":"z"}')
check "no token -> 403 on POST job" '403' "$NP"
CP=$(curl -s -o /dev/null -w "%{http_code}" -X POST $BASE/api/jobs -H "Authorization: Bearer $CTOK" \
   -H "Content-Type: application/json" -d '{"title":"x","description":"y","location":"z"}')
check "candidate -> 403 on POST job" '403' "$CP"
RA=$(curl -s -o /dev/null -w "%{http_code}" -X POST $BASE/api/applications -H "Authorization: Bearer $RTOK" \
   -H "Content-Type: application/json" -d "{\"jobId\":$JOBID}")
check "recruiter -> 403 on apply" '403' "$RA"

echo ""
echo "==================  $pass passed, $fail failed  =================="
exit $fail
